package com.sep490.backend.modules.vocabulary.service;

import com.sep490.backend.common.exception.LearningException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Chuẩn hóa tập trung từ loại (part of speech) và ánh xạ bí danh tương đương.
 */
public final class VocabularyPartOfSpeech {
    private static final Set<String> CANONICAL_VALUES =
            Set.of(
                    "noun",
                    "verb",
                    "adjective",
                    "adverb",
                    "pronoun",
                    "numeral",
                    "particle",
                    "conjunction",
                    "preposition",
                    "interjection",
                    "phrase",
                    "proverb",
                    "proper noun",
                    "abbreviation",
                    "determiner",
                    "prefix",
                    "suffix",
                    "classifier");

    private static final Map<String, String> ALIAS_TO_CANONICAL =
            Map.ofEntries(
                    Map.entry("adj", "adjective"),
                    Map.entry("adv", "adverb"),
                    Map.entry("pron", "pronoun"),
                    Map.entry("num", "numeral"),
                    Map.entry("conj", "conjunction"),
                    Map.entry("prep", "preposition"),
                    Map.entry("intj", "interjection"),
                    Map.entry("name", "proper noun"),
                    Map.entry("abbrev", "abbreviation"),
                    Map.entry("det", "determiner"));

    private static final Map<String, List<String>> CANONICAL_TO_EQUIVALENTS = buildEquivalents();

    private VocabularyPartOfSpeech() {}

    private static Map<String, List<String>> buildEquivalents() {
        Map<String, Set<String>> grouped = new LinkedHashMap<>();
        for (String canonical : CANONICAL_VALUES) {
            var variants = new LinkedHashSet<String>();
            variants.add(canonical);
            grouped.put(canonical, variants);
        }
        for (var entry : ALIAS_TO_CANONICAL.entrySet()) {
            grouped.computeIfAbsent(entry.getValue(), ignored -> new LinkedHashSet<>())
                    .add(entry.getKey());
        }
        Map<String, List<String>> result = new LinkedHashMap<>();
        for (var entry : grouped.entrySet()) {
            result.put(entry.getKey(), List.copyOf(entry.getValue()));
        }
        return Collections.unmodifiableMap(result);
    }

    /** Chuẩn hóa khóa so khớp: gom khoảng trắng, cắt đầu cuối và chuyển chữ thường. */
    public static String normalizeKey(String value) {
        if (value == null) return "";
        return value.replaceAll("[\\p{Z}\\s]+", " ").strip().toLowerCase(Locale.ROOT);
    }

    /** Trả về giá trị chuẩn hóa nếu từ loại thuộc danh mục được hỗ trợ. */
    public static Optional<String> resolveCanonical(String value) {
        String key = normalizeKey(value);
        if (key.isEmpty()) return Optional.empty();
        if (CANONICAL_VALUES.contains(key)) return Optional.of(key);
        return Optional.ofNullable(ALIAS_TO_CANONICAL.get(key));
    }

    /** Kiểm tra từ loại có nằm trong danh mục chuẩn hoặc bí danh hợp lệ hay không. */
    public static boolean isKnown(String value) {
        return resolveCanonical(value).isPresent();
    }

    /** Chuẩn hóa về giá trị chuẩn nếu hợp lệ, ngược lại giữ nguyên giá trị đã cắt khoảng trắng. */
    public static String canonicalizeOrKeep(String value) {
        if (value == null) return "";
        return resolveCanonical(value).orElseGet(() -> value.replaceAll("[\\p{Z}\\s]+", " ").strip());
    }

    /** Kiểm tra hợp lệ và chuẩn hóa từ loại khi tạo mới hoặc chỉnh sửa tường minh. */
    public static String requireValid(String value) {
        return resolveCanonical(value)
                .orElseThrow(
                        () ->
                                new LearningException(
                                        LearningException.Kind.INVALID,
                                        "Từ loại không hợp lệ."));
    }

    /** Trả về tất cả giá trị lưu trữ tương đương để truy vấn/kiểm tra trùng lặp. */
    public static List<String> equivalentValues(String value) {
        String key = normalizeKey(value);
        if (key.isEmpty()) return List.of();
        return resolveCanonical(key)
                .map(CANONICAL_TO_EQUIVALENTS::get)
                .orElseGet(() -> new ArrayList<>(List.of(key)));
    }

    /** So sánh tương đương ngữ nghĩa giữa hai giá trị từ loại. */
    public static boolean areEquivalent(String left, String right) {
        String leftKey = normalizeKey(left);
        String rightKey = normalizeKey(right);
        if (leftKey.isEmpty() || rightKey.isEmpty()) return false;
        Optional<String> leftCanonical = resolveCanonical(leftKey);
        Optional<String> rightCanonical = resolveCanonical(rightKey);
        if (leftCanonical.isPresent() && rightCanonical.isPresent()) {
            return leftCanonical.get().equals(rightCanonical.get());
        }
        return leftKey.equals(rightKey);
    }
}
