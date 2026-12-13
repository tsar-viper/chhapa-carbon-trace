package com.artisaneco.trace.controller;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();
    private final ObjectMapper mapper = new ObjectMapper();

    @Value("${llm.api-key:}")
    private String apiKey;

    @Value("${llm.base-url:https://openrouter.ai/api/v1/chat/completions}")
    private String baseUrl;

    @Value("${llm.model:openrouter/free}")
    private String model;

    public record ChatRequest(String message, String language, String contextSummary) {}
    public record ChatResponse(String reply, boolean liveModelUsed) {}

    @PostMapping
    public ChatResponse askGuide(@RequestBody ChatRequest req) {
        String lang = (req.language() == null || req.language().isBlank()) ? "en" : req.language();
        String userMsg = req.message() == null ? "" : req.message().trim();

        if (apiKey == null || apiKey.isBlank()) {
            return new ChatResponse(localGuideFallback(userMsg, lang), false);
        }

        try {
            String systemPrompt = """
                    You are a warm, practical guide for block-printing, weaving, and dyeing workshops in Jaipur (Sanganer & Bagru).
                    Keep answers short, simple, and structured in three parts when explaining rules:
                    1) What is it? 2) Why does it matter? 3) What should I do?
                    Reply in the user's selected language code (%s). Context: %s
                    """.formatted(lang, req.contextSummary() == null ? "General workshop" : req.contextSummary());

            String body = mapper.writeValueAsString(Map.of(
                    "model", model,
                    "messages", List.of(
                            Map.of("role", "system", "content", systemPrompt),
                            Map.of("role", "user", "content", userMsg)
                    )
            ));

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl))
                    .timeout(Duration.ofSeconds(25))
                    .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                    .header("HTTP-Referer", "http://localhost:8080")
                    .header("X-Title", "Chhapa Carbon Trace")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                JsonNode root = mapper.readTree(response.body());
                String content = root.path("choices").path(0).path("message").path("content").asText("");
                if (!content.isBlank()) {
                    return new ChatResponse(content.trim(), true);
                }
            }
        } catch (Exception ignored) {
        }

        return new ChatResponse(localGuideFallback(userMsg, lang), false);
    }

    private String localGuideFallback(String q, String lang) {
        String lower = q.toLowerCase();
        if ("hi".equals(lang)) {
            if (lower.contains("water") || lower.contains("pani") || lower.contains("waste")) {
                return "क्या है: धुलाई और रंगाई के बाद बचा पानी व रंग अवशेष।\nक्यों ज़रूरी है: सांगानेर/बगरू में भूजल और मिट्टी को सुरक्षित रखने के लिए।\nक्या करें: बिना उपचार सीधे नाले/खेत में न छोड़ें; पानी के अनुमान और री-यूज़ के विकल्प जांचें।";
            }
            return "क्या है: यह गाइड आपके काम (प्रिंटिंग, बुनाई, रंगाई) के पानी, ऊर्जा और नियमों को आसान भाषा में समझाती है।\nक्यों ज़रूरी है: कम लागत में बेहतर टिकाऊपन और नियम पालन के लिए।\nक्या करें: 'अपना हिसाब' में एक-एक आसान सवाल चुनें या 'नियम और जानकारी' देखें।";
        }
        return "What is it: A simple workshop guide for water, energy, waste, and local rules in Sanganer & Bagru.\nWhy does it matter: Helps cut waste and stay aligned with local standards without complex jargon.\nWhat should I do: Pick your craft, step through 'Your Hisaab' one question at a time, or open 'Rules & Guidance'.";
    }
}