package com.maksymtopor.musicai.model.groq;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Represents a message in a Groq AI conversation.
 *
 * <p>Messages are used to construct prompts for the Groq API,
 * with different roles defining the message's purpose in the conversation.
 *
 * <p>Valid roles:
 * <ul>
 *   <li><strong>system</strong>: Instructions for how the AI should behave</li>
 *   <li><strong>user</strong>: User input or questions</li>
 *   <li><strong>assistant</strong>: AI responses (for conversation history)</li>
 *   <li><strong>developer</strong>: Developer-specific instructions (advanced)</li>
 * </ul>
 *
 * @author Maksym Topor
 * @since 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GroqMessage {

    /**
     * The role of the message sender.
     *
     * <p>Common values: "system", "user", "assistant", "developer"
     */
    private String role;

    /**
     * The text content of the message.
     */
    private String content;
}