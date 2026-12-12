package org.minttwo.services;

import lombok.NonNull;
import org.minttwo.agent.FinancialAgent;
import org.minttwo.agent.categorizer.TransactionCategorizer;
import org.minttwo.data.models.internal.DetectedSubscription;
import org.minttwo.data.dataclients.AccountClient;
import org.minttwo.data.dataclients.AccountTransactionClient;
import org.minttwo.data.dataclients.MonthlySummaryClient;
import org.minttwo.data.exception.NotFoundException;
import org.minttwo.data.models.AccountModel;
import org.minttwo.data.models.AccountTransactionModel;
import org.minttwo.data.models.MonthlySummaryModel;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AccountService {
    private final AccountClient accountClient;
    private final AccountTransactionClient accountTransactionClient;
    private final MonthlySummaryClient monthlySummaryClient;
    private final TransactionCategorizer transactionCategorizer;
    private final SubscriptionDetector subscriptionDetector;
    private final FinancialAgent financialAgent;

    public AccountService(AccountClient accountClient, AccountTransactionClient accountTransactionClient,
                          MonthlySummaryClient monthlySummaryClient, TransactionCategorizer transactionCategorizer,
                          SubscriptionDetector subscriptionDetector, FinancialAgent financialAgent) {
        this.accountClient = accountClient;
        this.accountTransactionClient = accountTransactionClient;
        this.monthlySummaryClient = monthlySummaryClient;
        this.transactionCategorizer = transactionCategorizer;
        this.subscriptionDetector = subscriptionDetector;
        this.financialAgent = financialAgent;
    }

    public void createAccount(@NonNull AccountModel accountModel) {
        accountClient.create(accountModel);
    }

    public AccountModel getAccount(@NonNull String id) {
        return accountClient.loadById(id);
    }

    public List<AccountModel> listAccounts(@NonNull String userId) {
        return accountClient.loadByUserId(userId);
    }

    public void createAccountTransaction(@NonNull AccountTransactionModel accountTransactionModel) {
        AccountModel account = accountClient.loadById(accountTransactionModel.getAccountId());
        accountClient.update(
                account.toBuilder()
                        .balance(account.getBalance() - accountTransactionModel.getAmount())
                        .build()
        );
        String category = transactionCategorizer.categorize(accountTransactionModel.getTitle());
        accountTransactionClient.create(accountTransactionModel.toBuilder().category(category).build());
    }

    public AccountTransactionModel getAccountTransaction(@NonNull String id) {
        return accountTransactionClient.loadById(id);
    }

    public List<AccountTransactionModel> listAccountTransactions(@NonNull String accountId) {
        return accountTransactionClient.loadByAccountId(accountId);
    }

    public List<DetectedSubscription> listSubscriptions(@NonNull String accountId) {
        accountClient.loadById(accountId);
        List<AccountTransactionModel> transactions = accountTransactionClient.loadByAccountId(accountId);
        return subscriptionDetector.detect(transactions);
    }

    public String askAgent(@NonNull String accountId, @NonNull String question) {
        accountClient.loadById(accountId);
        return financialAgent.ask(accountId, question);
    }

    public MonthlySummaryModel getMonthlySummary(@NonNull String accountId, @NonNull String month) {
        MonthlySummaryModel summary = monthlySummaryClient.loadByAccountIdAndMonth(accountId, month);
        if (summary == null) {
            throw new NotFoundException(
                    String.format("No summary found for account %s and month %s", accountId, month), null);
        }
        return summary;
    }
}