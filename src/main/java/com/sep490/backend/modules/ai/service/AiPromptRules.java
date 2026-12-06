package com.sep490.backend.modules.ai.service;

/**
 * Prompt rules shared by every learner-facing AI feature (tutor, course coach, roleplay).
 *
 * They are appended in code rather than kept only in the prompt template files, so they still apply
 * when a template file is missing and the built-in fallback prompt is used.
 */
public final class AiPromptRules {

    private AiPromptRules() {
    }

    /** Keeps the Vietnamese the AI teaches natural and its facts about Vietnam correct. */
    public static final String VIETNAMESE_ACCURACY = """


            # VIETNAMESE ACCURACY (MANDATORY — learners copy what you write)
            1. Every Vietnamese word, phrase and example sentence must be real, natural Vietnamese that a native speaker would actually say, with correct diacritics on every word.
            2. Never invent words or put together words that do not go together. Use the standard collocation for each thing (e.g. broth is "ninh"/"hầm", never "chiên sôi"; the noodles in phở are "bánh phở").
            3. Facts about Vietnamese food, culture, places, history and customs must be correct. Do not pair a dish with ingredients, sauces or customs that belong to another dish (e.g. phở is served with fresh herbs, lime, chili and hành lá, not with mắm tôm).
            4. If you are not sure about a fact or a word, say so briefly or keep the statement general. Never guess specific details.
            5. Prefer short, simple, correct sentences over long, decorative ones.
            6. Before replying, check your Vietnamese silently for wrong words, odd word combinations and wrong facts, and fix them. Do not show this check to the learner.
            """;
}
