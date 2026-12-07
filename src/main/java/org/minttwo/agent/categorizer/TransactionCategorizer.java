package org.minttwo.agent.categorizer;

import com.google.genai.Client;
import com.google.genai.types.Candidate;
import com.google.genai.types.Content;
import com.google.genai.types.GenerateContentResponse;
import com.google.genai.types.Part;
import lombok.NonNull;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TransactionCategorizer {
    private static final String MODEL = "gemini-3.1-flash-lite";
    private static final List<String> ALLOWED_CATEGORIES = List.of(
            "Food & Drink", "Transport", "Shopping", "Bills", "Entertainment", "Other"
    );

    private final Client geminiClient;

    public TransactionCategorizer(Client geminiClient) {
        this.geminiClient = geminiClient;
    }

    public String categorize(@NonNull String title) {
        List<Content> contents = List.of(
                Content.builder()
                        .role("user")
                        .parts(List.of(Part.builder().text(buildPrompt(title)).build()))
                        .build()
        );

        GenerateContentResponse response = geminiClient.models.generateContent(MODEL, contents, null);
        String category = extractText(response).trim();

        return ALLOWED_CATEGORIES.contains(category) ? category : "Other";
    }

    private String buildPrompt(String title) {
        return String.format("""
                Categorize this bank transaction into exactly one of these categories:
                Food & Drink, Transport, Shopping, Bills, Entertainment, Other

                Transaction: %s

                Reply with only the category name, nothing else.
                """, title);
    }

    private String extractText(GenerateContentResponse response) {
        List<Candidate> candidates = response.candidates().orElse(List.of());
        if (candidates.isEmpty()) return "Other";

        List<Part> parts = candidates.get(0).content()
                .flatMap(Content::parts)
                .orElse(List.of());

        String joined = parts.stream()
                .filter(p -> p.text().isPresent())
                .map(p -> p.text().get())
                .reduce("", String::concat);

        return joined.trim();
    }
}