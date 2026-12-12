package org.minttwo.agent;

import org.junit.jupiter.api.Test;
import org.minttwo.data.models.internal.DetectedSubscription;
import org.minttwo.services.SubscriptionDetector;
import org.minttwo.data.models.AccountTransactionModel;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class SubscriptionDetectorTest {

    private final SubscriptionDetector subject = new SubscriptionDetector();

    @Test
    void recurringTransaction_appearsIn3Months_isDetectedAsSubscription() {
        List<AccountTransactionModel> transactions = List.of(
                transaction("Netflix", 15.99, "2026-09-03"),
                transaction("Netflix", 15.99, "2026-10-03"),
                transaction("Netflix", 15.99, "2026-11-03")
        );

        List<DetectedSubscription> result = subject.detect(transactions);

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().getTitle()).isEqualTo("Netflix");
        assertThat(result.getFirst().getAmount()).isEqualTo(15.99);
        assertThat(result.getFirst().getMonthlyCount()).isEqualTo(3);
    }

    @Test
    void recurringTransaction_appearsIn2MonthsOnly_isNotDetected() {
        List<AccountTransactionModel> transactions = List.of(
                transaction("Spotify", 9.99, "2026-10-05"),
                transaction("Spotify", 9.99, "2026-11-05")
        );

        List<DetectedSubscription> result = subject.detect(transactions);

        assertThat(result).isEmpty();
    }

    @Test
    void sameTransactionTwiceInOneMonth_countsAsOneMonth() {
        List<AccountTransactionModel> transactions = List.of(
                transaction("Netflix", 15.99, "2026-09-01"),
                transaction("Netflix", 15.99, "2026-09-15"),  // same month, different day
                transaction("Netflix", 15.99, "2026-10-03")
        );

        List<DetectedSubscription> result = subject.detect(transactions);

        assertThat(result).isEmpty();  // only 2 distinct months, not 3
    }

    @Test
    void sameTitle_differentAmount_treatedAsSeparate() {
        List<AccountTransactionModel> transactions = List.of(
                transaction("Grocery Store", 78.50, "2026-09-07"),
                transaction("Grocery Store", 92.10, "2026-10-06"),
                transaction("Grocery Store", 85.50, "2026-11-08")
        );

        List<DetectedSubscription> result = subject.detect(transactions);

        assertThat(result).isEmpty();  // varying amounts = not a subscription
    }

    @Test
    void emptyTransactions_returnsEmptyList() {
        List<DetectedSubscription> result = subject.detect(List.of());

        assertThat(result).isEmpty();
    }

    @Test
    void multipleSubscriptions_allDetected() {
        List<AccountTransactionModel> transactions = List.of(
                transaction("Netflix", 15.99, "2026-09-03"),
                transaction("Netflix", 15.99, "2026-10-03"),
                transaction("Netflix", 15.99, "2026-11-03"),
                transaction("Spotify", 9.99, "2026-09-05"),
                transaction("Spotify", 9.99, "2026-10-05"),
                transaction("Spotify", 9.99, "2026-11-05"),
                transaction("Uber", 18.00, "2026-09-12"),   // non-subscription
                transaction("Uber", 22.50, "2026-10-25")    // non-subscription
        );

        List<DetectedSubscription> result = subject.detect(transactions);

        assertThat(result).hasSize(2);
        assertThat(result).extracting(DetectedSubscription::getTitle)
                .containsExactlyInAnyOrder("Netflix", "Spotify");
    }

    private AccountTransactionModel transaction(String title, double amount, String date) {
        return AccountTransactionModel.builder()
                .title(title)
                .amount(amount)
                .createdAt(LocalDateTime.parse(date + "T09:00:00"))
                .build();
    }
}