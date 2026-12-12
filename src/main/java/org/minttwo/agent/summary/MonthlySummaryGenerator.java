package org.minttwo.agent.summary;

import com.google.genai.Client;
import com.google.genai.types.Candidate;
import com.google.genai.types.Content;
import com.google.genai.types.GenerateContentResponse;
import com.google.genai.types.Part;
import org.minttwo.data.dataclients.AccountTransactionClient;
import org.minttwo.data.models.AccountTransactionModel;
import org.springframework.stereotype.Service;

import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class MonthlySummaryGenerator {
    private static final String MODEL = "gemini-3.1-flash-lite";

    private final Client geminiClient;
    private final AccountTransactionClient accountTransactionClient;

    public MonthlySummaryGenerator(Client geminiClient, AccountTransactionClient accountTransactionClient) {
        this.geminiClient = geminiClient;
        this.accountTransactionClient = accountTransactionClient;
    }

    public String generate(String accountId, String month) {
        YearMonth yearMonth = YearMonth.parse(month);

        List<AccountTransactionModel> transactions = accountTransactionClient.loadByAccountId(accountId)
                .stream()
                .filter(t -> t.getCreatedAt() != null &&
                        YearMonth.from(t.getCreatedAt()).equals(yearMonth))
                .toList();

        if (transactions.isEmpty()) {
            return "No transactions found for " + month + ".";
        }

        Map<String, Double> categoryTotals = transactions.stream()
                .collect(Collectors.groupingBy(
                        t -> t.getCategory() != null ? t.getCategory() : "Other",
                        Collectors.summingDouble(AccountTransactionModel::getAmount)
                ));

        List<Content> contents = List.of(
                Content.builder()
                        .role("user")
                        .parts(List.of(Part.builder().text(buildPrompt(month, categoryTotals)).build()))
                        .build()
        );

        GenerateContentResponse response = geminiClient.models.generateContent(MODEL, contents, null);
        return extractText(response);
    }

    private String buildPrompt(String month, Map<String, Double> categoryTotals) {
        StringBuilder breakdown = new StringBuilder();
        categoryTotals.forEach((category, total) ->
                breakdown.append(String.format("  %s: $%.2f%n", category, total)));

        return String.format("""
                Here is a spending breakdown for %s:
                %s
                Write a short, friendly monthly financial summary in 2-3 sentences.
                Mention the biggest spending category and give one practical tip.
                """, month, breakdown);
    }

    private String extractText(GenerateContentResponse response) {
        List<Candidate> candidates = response.candidates().orElse(List.of());
        if (candidates.isEmpty()) return "Could not generate summary.";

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