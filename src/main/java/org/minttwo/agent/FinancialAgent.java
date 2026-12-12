package org.minttwo.agent;

import com.google.genai.Client;
import com.google.genai.types.Candidate;
import com.google.genai.types.Content;
import com.google.genai.types.FunctionCall;
import com.google.genai.types.FunctionDeclaration;
import com.google.genai.types.FunctionResponse;
import com.google.genai.types.GenerateContentConfig;
import com.google.genai.types.GenerateContentResponse;
import com.google.genai.types.Part;
import com.google.genai.types.Schema;
import com.google.genai.types.Tool;
import com.google.genai.types.Type;
import lombok.NonNull;
import org.minttwo.data.dataclients.AccountTransactionClient;
import org.minttwo.data.dataclients.MonthlySummaryClient;
import org.minttwo.data.models.AccountTransactionModel;
import org.minttwo.data.models.MonthlySummaryModel;
import org.minttwo.services.SubscriptionDetector;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class FinancialAgent {

    private static final String MODEL = "gemini-3.1-flash-lite";
    private static final int MAX_TURNS = 5;

    private final Client geminiClient;
    private final SubscriptionDetector subscriptionDetector;
    private final AccountTransactionClient accountTransactionClient;
    private final MonthlySummaryClient monthlySummaryClient;

    public FinancialAgent(Client geminiClient, SubscriptionDetector subscriptionDetector,
                          AccountTransactionClient accountTransactionClient,
                          MonthlySummaryClient monthlySummaryClient) {
        this.geminiClient = geminiClient;
        this.subscriptionDetector = subscriptionDetector;
        this.accountTransactionClient = accountTransactionClient;
        this.monthlySummaryClient = monthlySummaryClient;
    }

    public String ask(@NonNull String accountId, @NonNull String question) {
        GenerateContentConfig config = GenerateContentConfig.builder()
                .tools(buildTools())
                .build();

        List<Content> history = new ArrayList<>();
        history.add(Content.builder()
                .role("user")
                .parts(List.of(Part.builder().text(question).build()))
                .build());

        for (int turn = 0; turn < MAX_TURNS; turn++) {
            GenerateContentResponse response = geminiClient.models.generateContent(MODEL, history, config);

            Content modelContent = response.candidates()
                    .flatMap(c -> c.isEmpty() ? Optional.empty() : Optional.of(c.get(0)))
                    .flatMap(Candidate::content)
                    .orElseThrow(() -> new RuntimeException("No content in Gemini response"));

            history.add(modelContent);

            List<Part> parts = modelContent.parts().orElse(List.of());
            List<Part> functionCallParts = parts.stream()
                    .filter(p -> p.functionCall().isPresent())
                    .toList();

            if (functionCallParts.isEmpty()) {
                return parts.stream()
                        .filter(p -> p.text().isPresent())
                        .map(p -> p.text().get())
                        .reduce("", String::concat)
                        .trim();
            }

            List<Part> toolResponseParts = functionCallParts.stream()
                    .map(p -> executeTool(accountId, p.functionCall().get()))
                    .toList();

            history.add(Content.builder()
                    .role("user")
                    .parts(toolResponseParts)
                    .build());
        }

        return "I was unable to complete the analysis within the allowed steps.";
    }

    private Part executeTool(String accountId, FunctionCall call) {
        String name = call.name().orElse("");
        Map<String, Object> result = switch (name) {
            case "detect_subscriptions" -> runDetectSubscriptions(accountId);
            case "get_transactions" -> runGetTransactions(accountId);
            case "get_monthly_summary" -> {
                String month = call.args()
                        .map(a -> a.get("month"))
                        .map(Object::toString)
                        .orElse("");
                yield runGetMonthlySummary(accountId, month);
            }
            default -> Map.of("error", "Unknown tool: " + name);
        };

        return Part.builder()
                .functionResponse(FunctionResponse.builder()
                        .name(name)
                        .response(result)
                        .build())
                .build();
    }

    private Map<String, Object> runDetectSubscriptions(String accountId) {
        List<Map<String, Object>> items = subscriptionDetector
                .detect(accountTransactionClient.loadByAccountId(accountId))
                .stream()
                .map(s -> Map.<String, Object>of(
                        "title", s.getTitle(),
                        "amount", s.getAmount(),
                        "category", s.getCategory() != null ? s.getCategory() : "Unknown",
                        "monthlyCount", s.getMonthlyCount()
                ))
                .collect(Collectors.toList());
        return Map.<String, Object>of("subscriptions", items);
    }

    private Map<String, Object> runGetTransactions(String accountId) {
        List<Map<String, Object>> items = accountTransactionClient.loadByAccountId(accountId)
                .stream()
                .map(t -> Map.<String, Object>of(
                        "title", t.getTitle(),
                        "amount", t.getAmount(),
                        "category", t.getCategory() != null ? t.getCategory() : "Unknown"
                ))
                .collect(Collectors.toList());
        return Map.<String, Object>of("transactions", items);
    }

    private Map<String, Object> runGetMonthlySummary(String accountId, String month) {
        MonthlySummaryModel summary = monthlySummaryClient.loadByAccountIdAndMonth(accountId, month);
        if (summary == null) {
            return Map.of("error", "No summary found for month: " + month);
        }
        return Map.of("month", summary.getMonth(), "summary", summary.getSummary());
    }

    private List<Tool> buildTools() {
        FunctionDeclaration detectSubscriptions = FunctionDeclaration.builder()
                .name("detect_subscriptions")
                .description("Detects recurring subscription charges for the account based on transaction history")
                .build();

        FunctionDeclaration getTransactions = FunctionDeclaration.builder()
                .name("get_transactions")
                .description("Returns all transactions for the account")
                .build();

        FunctionDeclaration getMonthlySummary = FunctionDeclaration.builder()
                .name("get_monthly_summary")
                .description("Returns the AI-generated monthly summary for a given month (format: YYYY-MM)")
                .parameters(Schema.builder()
                        .type(new Type(Type.Known.OBJECT))
                        .properties(Map.of(
                                "month", Schema.builder()
                                        .type(new Type(Type.Known.STRING))
                                        .description("Month in YYYY-MM format, e.g. 2026-11")
                                        .build()
                        ))
                        .required(List.of("month"))
                        .build())
                .build();

        return List.of(Tool.builder()
                .functionDeclarations(List.of(detectSubscriptions, getTransactions, getMonthlySummary))
                .build());
    }
}