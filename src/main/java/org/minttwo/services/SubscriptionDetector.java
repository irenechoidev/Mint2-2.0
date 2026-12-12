package org.minttwo.services;

import org.minttwo.data.models.AccountTransactionModel;
import org.minttwo.data.models.internal.DetectedSubscription;
import org.springframework.stereotype.Service;

import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class SubscriptionDetector {

    private static final int MIN_MONTHS = 3;

    public List<DetectedSubscription> detect(List<AccountTransactionModel> transactions) {
        return transactions.stream()
                .filter(t -> t.getCreatedAt() != null)
                .collect(Collectors.groupingBy(t -> t.getTitle() + "|" + t.getAmount()))
                .entrySet().stream()
                .filter(entry -> distinctMonthCount(entry.getValue()) >= MIN_MONTHS)
                .map(entry -> toSubscription(entry.getValue()))
                .collect(Collectors.toList());
    }

    private long distinctMonthCount(List<AccountTransactionModel> transactions) {
        return transactions.stream()
                .map(t -> YearMonth.from(t.getCreatedAt()))
                .distinct()
                .count();
    }

    private DetectedSubscription toSubscription(List<AccountTransactionModel> transactions) {
        AccountTransactionModel sample = transactions.getFirst();
        return new DetectedSubscription(
                sample.getTitle(),
                sample.getAmount(),
                sample.getCategory(),
                (int) distinctMonthCount(transactions)
        );
    }
}