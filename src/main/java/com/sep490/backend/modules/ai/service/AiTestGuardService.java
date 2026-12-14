/**
 * Chặn AI giúp người học khi đang làm bài kiểm tra (chống gian lận).
 */
package com.sep490.backend.modules.ai.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.sep490.backend.common.exception.AppException;
import com.sep490.backend.common.exception.ErrorCode;
import com.sep490.backend.modules.learning.shared.repository.ContentStore;
import java.text.Normalizer;
import java.util.*;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Keeps Hola AI out of tests:
 * - blocks every AI call while the learner has an open quiz attempt or path assessment;
 * - afterwards refuses to solve questions the learner saw in tests they have not passed yet.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AiTestGuardService {

    /** Questions listed in the system prompt (most recent first). */
    static final int MAX_PROMPT_QUESTIONS = 20;
    private static final int MAX_LOADED_QUESTIONS = 300;
    private static final double TOKEN_OVERLAP_THRESHOLD = 0.7;
    private static final Pattern MARKS = Pattern.compile("\\p{M}+");
    private static final Pattern NON_WORD = Pattern.compile("[^\\p{L}\\p{N}]+");

    /** Filler words learners use when asking the AI; they say nothing about the question itself. */
    private static final Set<String> FILLER = Set.copyOf(Arrays.asList(
            // Vietnamese (accent-stripped)
            "cho", "hoi", "minh", "toi", "em", "anh", "chi", "ban", "cau", "nay", "do", "dap", "an", "nao",
            "la", "gi", "giup", "voi", "nhe", "nha", "a", "ah", "oi", "vay", "the", "sao", "khong", "co",
            "dung", "sai", "chon", "giai", "thich", "hay", "biet", "xin", "vui", "long", "ve", "cua", "trong",
            "duoc", "phai", "nghia", "y", "va", "hoac", "hoi", "thi", "ma", "nhu", "de",
            // English
            "what", "is", "are", "the", "an", "of", "in", "on", "to", "for", "and", "or", "how", "which",
            "why", "who", "when", "where", "does", "do", "did", "you", "me", "my", "i", "please", "help",
            "answer", "answers", "correct", "right", "wrong", "question", "this", "that", "it", "can", "could",
            "would", "should", "tell", "explain", "mean", "means", "choose", "pick", "option", "options"));

    /** Phrases that show the learner wants the answer of a question rather than an explanation. */
    private static final List<String> ANSWER_SEEKING = List.of(
            "dung khong", "chon cau nao", "chon dap an", "dap an", "dap an nao", "cau nao dung", "dung hay sai",
            "phuong an", "correct", "which one", "right answer", "the answer", "true or false");

    private final ContentStore db;

    public record ViewedQuestion(String prompt, String promptVi, List<String> options) {}

    // ------------------------------------------------------------------ active test

    /** Người học có đang làm bài kiểm tra không. */
    public boolean isInActiveTest(Long userId) {
        if (userId == null) return false;
        try {
            long quizzes = db.count("""
                    SELECT COUNT(*) FROM quiz_attempts
                    WHERE user_id=? AND status='IN_PROGRESS'
                      AND (expires_at IS NULL OR expires_at > CURRENT_TIMESTAMP)
                    """, userId);
            if (quizzes > 0) return true;
            return db.count("""
                    SELECT COUNT(*) FROM learning_path_assessments
                    WHERE user_id=? AND status='IN_PROGRESS'
                    """, userId) > 0;
        } catch (Exception e) {
            // The guard must not take the AI down when the learning tables are unreachable.
            log.warn("[AiTestGuard] Could not check active tests for user {}: {}", userId, e.getMessage());
            return false;
        }
    }

    /** Báo lỗi nếu đang làm bài kiểm tra. */
    public void assertNotInActiveTest(Long userId) {
        if (isInActiveTest(userId)) throw new AppException(ErrorCode.AI_BLOCKED_DURING_TEST);
    }

    // ------------------------------------------------------------------ viewed questions

    /**
     * Questions the learner has seen in quizzes they have not passed yet and in path assessments
     * that are not completed, most recent first.
     */
    public List<ViewedQuestion> loadUnpassedViewedQuestions(Long userId) {
        if (userId == null) return List.of();
        var result = new ArrayList<ViewedQuestion>();
        var seen = new HashSet<String>();
        try {
            for (var row : db.rows("""
                    SELECT v.id, v.prompt, v.prompt_vi, v.options_snapshot_json
                    FROM question_versions v
                    WHERE v.id IN (
                      SELECT ans.question_version_id FROM quiz_answers ans
                      JOIN quiz_attempts qa ON qa.id = ans.attempt_id
                      WHERE qa.user_id = ?
                        AND NOT EXISTS (
                          SELECT 1 FROM quiz_attempts p
                          WHERE p.user_id = qa.user_id AND p.quiz_id = qa.quiz_id
                            AND p.status = 'SUBMITTED' AND p.passed = true))
                    ORDER BY v.id DESC
                    LIMIT ?
                    """, userId, MAX_LOADED_QUESTIONS)) {
                add(result, seen, text(row.get("prompt")), text(row.get("promptVi")),
                        optionTexts(db.json(row.get("optionsSnapshotJson"))));
            }
            for (var row : db.rows("""
                    SELECT questions_json FROM learning_path_assessments
                    WHERE user_id = ? AND status <> 'COMPLETED' AND questions_json IS NOT NULL
                    ORDER BY path_revision DESC
                    """, userId)) {
                JsonNode questions = db.json(row.get("questionsJson"));
                if (questions == null || !questions.isArray()) continue;
                for (var question : questions) {
                    add(result, seen, question.path("prompt").asText(""), question.path("promptVi").asText(""),
                            optionTexts(question.path("options")));
                }
            }
        } catch (Exception e) {
            log.warn("[AiTestGuard] Could not load viewed test questions for user {}: {}", userId, e.getMessage());
        }
        return result;
    }

    private static void add(List<ViewedQuestion> into, Set<String> seen, String prompt, String promptVi, List<String> options) {
        String key = fold(prompt) + "|" + fold(promptVi);
        if (key.equals("|") || !seen.add(key)) return;
        into.add(new ViewedQuestion(prompt, promptVi, options));
    }

    private static List<String> optionTexts(JsonNode options) {
        if (options == null || !options.isArray()) return List.of();
        var texts = new LinkedHashSet<String>();
        for (var option : options) {
            for (String field : List.of("text", "textVi", "textEn")) {
                String value = option.path(field).asText("").trim();
                if (!value.isEmpty()) texts.add(value);
            }
        }
        return List.copyOf(texts);
    }

    // ------------------------------------------------------------------ matching

    /** Returns the viewed question the message asks about, if any. */
    public Optional<ViewedQuestion> matchViewedTestQuestion(String userText, List<ViewedQuestion> questions) {
        if (userText == null || userText.isBlank() || questions == null || questions.isEmpty()) return Optional.empty();
        String message = fold(userText);
        if (message.isEmpty()) return Optional.empty();
        String paddedMessage = " " + message + " ";
        Set<String> messageTokens = contentTokens(message);
        boolean seeksAnswer = ANSWER_SEEKING.stream().anyMatch(phrase -> paddedMessage.contains(" " + phrase + " "));

        for (var question : questions) {
            for (String prompt : List.of(question.prompt(), question.promptVi())) {
                String folded = fold(prompt);
                if (folded.isEmpty()) continue;
                // 1. The question (or a long chunk of it) was pasted into the chat.
                if (folded.length() >= 12 && paddedMessage.contains(" " + folded + " ")) return Optional.of(question);
                if (message.length() >= 15 && messageTokens.size() >= 4 && (" " + folded + " ").contains(paddedMessage)) {
                    return Optional.of(question);
                }
                // 2. The learner retyped most of the question from memory.
                Set<String> promptTokens = contentTokens(folded);
                if (promptTokens.size() >= 3) {
                    long shared = promptTokens.stream().filter(messageTokens::contains).count();
                    if ((double) shared / promptTokens.size() >= TOKEN_OVERLAP_THRESHOLD) return Optional.of(question);
                }
            }
            // 3. The learner listed the choices of the question.
            int optionHits = 0;
            for (String option : question.options()) {
                String folded = fold(option);
                if (folded.isEmpty() || FILLER.contains(folded)) continue;
                if (!paddedMessage.contains(" " + folded + " ")) continue;
                optionHits++;
                if (seeksAnswer && folded.split(" ").length >= 5) return Optional.of(question);
            }
            if (optionHits >= 2) return Optional.of(question);
        }
        return Optional.empty();
    }

    /** Lowercase, accent-free, punctuation-free text with single spaces. */
    static String fold(String value) {
        if (value == null || value.isBlank()) return "";
        String text = Normalizer.normalize(value.toLowerCase(Locale.ROOT), Normalizer.Form.NFD);
        text = MARKS.matcher(text).replaceAll("").replace('đ', 'd');
        return NON_WORD.matcher(text).replaceAll(" ").trim();
    }

    private static Set<String> contentTokens(String folded) {
        var tokens = new LinkedHashSet<String>();
        for (String token : folded.split(" ")) {
            if (!token.isBlank() && !FILLER.contains(token)) tokens.add(token);
        }
        return tokens;
    }

    // ------------------------------------------------------------------ replies & prompts

    /** Câu từ chối. */
    public String refusalMessage(boolean english) {
        return english
                ? "I can't help solve a question from a test you haven't passed yet. 🙂\n\n"
                + "I'm happy to explain the lesson behind it instead: ask me about the vocabulary, grammar "
                + "or pronunciation in general and I'll walk you through it so you can solve the test on your own."
                : "Mình không thể giúp giải câu hỏi thuộc bài kiểm tra bạn chưa vượt qua. 🙂\n\n"
                + "Thay vào đó, bạn hãy hỏi mình về kiến thức chung của bài học (từ vựng, ngữ pháp, phát âm…), "
                + "mình sẽ giải thích để bạn tự làm được bài nhé!";
    }

    /** Extra system-prompt rules listing the most recent unpassed test questions; empty when there are none. */
    public String buildAntiCheatPromptSection(List<ViewedQuestion> questions) {
        if (questions == null || questions.isEmpty()) return "";
        var section = new StringBuilder("\n\n# QUY TẮC CHỐNG GIAN LẬN BÀI KIỂM TRA (BẮT BUỘC)\n")
                .append("Học viên đã xem các câu hỏi dưới đây trong bài kiểm tra mà họ CHƯA vượt qua. ")
                .append("Nếu học viên hỏi lại, diễn đạt lại, dịch sang ngôn ngữ khác hoặc liệt kê đáp án của bất kỳ câu nào ")
                .append("để xin đáp án đúng, hãy lịch sự TỪ CHỐI, không nêu, không gợi ý, không loại trừ đáp án. ")
                .append("Thay vào đó hướng học viên ôn lại kiến thức chung của bài học. ")
                .append("Nếu học viên hỏi kiến thức bài học chung (không nhằm giải các câu này) thì vẫn giải thích bình thường.\n")
                .append("Danh sách câu hỏi:\n");
        int index = 1;
        for (var question : questions.subList(0, Math.min(MAX_PROMPT_QUESTIONS, questions.size()))) {
            String vi = question.promptVi() == null ? "" : question.promptVi().trim();
            String en = question.prompt() == null ? "" : question.prompt().trim();
            String line = !vi.isEmpty() && !en.isEmpty() && !vi.equals(en) ? vi + " / " + en : (!vi.isEmpty() ? vi : en);
            section.append(index++).append(". ").append(truncate(line, 240));
            if (!question.options().isEmpty()) {
                section.append(" (Lựa chọn: ").append(truncate(String.join(" | ", question.options()), 200)).append(")");
            }
            section.append('\n');
        }
        return section.toString();
    }

    private static String truncate(String value, int max) {
        return value.length() <= max ? value : value.substring(0, max) + "…";
    }

    private static String text(Object value) {
        return value == null ? "" : value.toString();
    }
}
