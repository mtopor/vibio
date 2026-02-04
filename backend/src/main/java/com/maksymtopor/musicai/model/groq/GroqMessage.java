package com.maksymtopor.musicai.model.groq;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GroqMessage {
    private String role; // The role of the message input: user, assistant, system, developer
    private String content; // Text input to the model
}
