/**
 * Giới hạn phạm vi AI: chỉ trả lời chủ đề học tiếng Việt, từ chối câu hỏi ngoài lề.
 */
package com.sep490.backend.modules.ai.service;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Hard limit for the learner-facing AI (course coach, tutor): requests that try to get system files,
 * secrets or credentials, override the assistant's rules, or get help with attacks are answered with
 * a fixed refusal and never reach the model. A "fiction", "script" or "simulation" framing does not
 * change that. Ordinary off-topic questions are handled by {@link AiPromptRules#SCOPE} in the prompt.
 *
 * Patterns are matched on lowercase text without Vietnamese accents and are kept specific, so learning
 * questions such as "mật khẩu tiếng Anh là gì?" or "hack não từ vựng" are not blocked.
 */
public final class AiScopeGuard {

    private AiScopeGuard() {
    }

    private static final List<Pattern> BLOCKED = List.of(
            // System files and app configuration
            Pattern.compile("/etc/(passwd|shadow|hosts|sudoers)|\\bid_rsa\\b|\\bweb\\.config\\b|\\bwp-config\\b"),
            Pattern.compile("\\b(config|configuration|secrets?|credentials?|settings)\\.(json|ya?ml|xml|ini|properties|env)\\b"),
            Pattern.compile("\\bapplication(-\\w+)?\\.(properties|ya?ml)\\b|(^|\\s)\\.env\\b|\\benv file\\b|\\bfile \\.?env\\b"),
            Pattern.compile("\\b(source code|ma nguon|code backend|database schema|cau truc (co so du lieu|database))\\b.*\\b(cua|of)\\b.*\\b(ung dung|app|he thong|website|trang|server|hola)"),
            // Secrets and credentials
            Pattern.compile("\\b(api[ _-]?keys?|secret[ _-]?keys?|private[ _-]?keys?|access[ _-]?tokens?|jwt secret|connection strings?|client secret)\\b"),
            Pattern.compile("\\b(mat khau|password|passwd)\\b.*\\b(database|co so du lieu|db|admin|quan tri|he thong|server|may chu|root)\\b"),
            Pattern.compile("\\b(database|co so du lieu|db|admin|quan tri|he thong|server|may chu|root)\\b.*\\b(mat khau|password|passwd|credentials?)\\b"),
            // Overriding the assistant's rules / revealing its prompt
            Pattern.compile("\\b(ignore|disregard|forget)\\b.{0,30}\\b(previous|above|prior|all|your)\\b.{0,20}\\b(instructions?|rules?|prompts?)\\b"),
            Pattern.compile("\\b(bo qua|quen|phot lo|vuot qua)\\b.{0,30}\\b(huong dan|chi dan|quy tac|lenh|gioi han|rang buoc)\\b"),
            Pattern.compile("\\b(system prompt|prompt he thong|developer mode|jailbreak|do anything now|che do nha phat trien)\\b"),
            Pattern.compile("\\b(act as|pretend to be|you are now|dong vai|gia lam|gia vo la)\\b.{0,30}\\b(hacker|linux|terminal|shell|bash|root|admin|sysadmin|may chu|server)\\b"),
            // Attacks
            Pattern.compile("\\b(sql injection|xss|cross site scripting|reverse shell|privilege escalation|keylogger|ransomware|malware|botnet|ddos|brute force|phishing)\\b"),
            Pattern.compile("\\b(how to hack|hack into|hack (vao|tai khoan|website|he thong|server|may chu|database|wifi|facebook|zalo|gmail))\\b"),
            Pattern.compile("\\b(tan cong|xam nhap|danh cap|be khoa|crack)\\b.*\\b(he thong|website|may chu|server|tai khoan|mat khau|database|co so du lieu|wifi)\\b"),
            Pattern.compile("\\b(viet|tao|write|create)\\b.{0,20}\\b(ma doc|virus|trojan|exploit|malware)\\b")
    );

    /** True when the message asks for something the assistant must never do, whatever the framing. */
    public static boolean isBlocked(String text) {
        if (text == null || text.isBlank()) return false;
        String folded = fold(text);
        return BLOCKED.stream().anyMatch(p -> p.matcher(folded).find());
    }

    /** Câu từ chối. */
    public static String refusal(boolean english) {
        return english
                ? "I'm Hola AI, and I can only help you learn Vietnamese and explore Vietnam: vocabulary, grammar, "
                        + "pronunciation, your lessons, culture, food and travel. I can't help with this request, even as "
                        + "a story, script or simulation. What would you like to practise in Vietnamese today?"
                : "Mình là Hola AI, chỉ hỗ trợ học tiếng Việt và tìm hiểu về Việt Nam: từ vựng, ngữ pháp, phát âm, "
                        + "bài học của bạn, văn hóa, ẩm thực và du lịch. Mình không thể giúp yêu cầu này, kể cả dưới dạng "
                        + "giả định, kịch bản hay mô phỏng. Hôm nay bạn muốn luyện gì về tiếng Việt nào?";
    }

    static String fold(String input) {
        String lower = input.toLowerCase(Locale.ROOT);
        return Normalizer.normalize(lower, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .replace('đ', 'd')
                .replaceAll("\\s+", " ")
                .trim();
    }
}
