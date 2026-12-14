/**
 * Ý định của tin nhắn (hỏi nghĩa, sửa ngữ pháp, chào hỏi…).
 */
package com.sep490.backend.modules.ai.service;

/**
 * ConversationIntent - Detected intent behind the learner's message.
 * Enables the AI Tutor to adapt naturally instead of forcing grammar lessons.
 */
public enum ConversationIntent {
    CASUAL_CHAT,
    PRONUNCIATION,
    VOCABULARY,
    TRANSLATION,
    GRAMMAR_CORRECTION,
    PRACTICE,
    CONTEXTUAL_FOLLOW_UP,
    UNCLEAR
}
