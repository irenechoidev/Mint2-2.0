package org.minttwo.agent.summary;

import org.minttwo.data.dataclients.AccountClient;
import org.minttwo.data.dataclients.MonthlySummaryClient;
import org.minttwo.data.models.AccountModel;
import org.minttwo.data.models.MonthlySummaryModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.YearMonth;
import java.util.List;

@Component
public class MonthlySummaryJob {
    private static final Logger log = LoggerFactory.getLogger(MonthlySummaryJob.class);

    private final AccountClient accountClient;
    private final MonthlySummaryGenerator summaryGenerator;
    private final MonthlySummaryClient monthlySummaryClient;

    public MonthlySummaryJob(AccountClient accountClient, MonthlySummaryGenerator summaryGenerator,
                             MonthlySummaryClient monthlySummaryClient) {
        this.accountClient = accountClient;
        this.summaryGenerator = summaryGenerator;
        this.monthlySummaryClient = monthlySummaryClient;
    }

    @Scheduled(cron = "0 0 1 * * *")
    public void run() {
        String month = YearMonth.now().minusMonths(1).toString();
        log.info("Generating monthly summaries for {}", month);

        List<AccountModel> accounts = accountClient.loadAll();
        for (AccountModel account : accounts) {
            try {
                String summary = summaryGenerator.generate(account.getId(), month);
                monthlySummaryClient.save(MonthlySummaryModel.builder()
                        .accountId(account.getId())
                        .month(month)
                        .summary(summary)
                        .build());
                log.info("Saved summary for account {}", account.getId());
            } catch (Exception e) {
                log.error("Failed to generate summary for account {}: {}", account.getId(), e.getMessage());
            }
        }
    }
}