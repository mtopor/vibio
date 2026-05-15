package com.maksymtopor.musicai.model.groq;

import java.util.List;

public record GroqResponse(List<Choice> choices) {

    public record Choice(Message message) {}

    public record Message(String content) {}
}
