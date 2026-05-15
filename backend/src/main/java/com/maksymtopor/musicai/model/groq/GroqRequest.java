package com.maksymtopor.musicai.model.groq;

import java.util.List;

public record GroqRequest(String model, List<GroqMessage> messages, Double temperature) {}
