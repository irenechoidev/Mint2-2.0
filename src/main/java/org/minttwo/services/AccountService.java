package org.minttwo.services;

import lombok.NonNull;
import org.minttwo.agent.categorizer.TransactionCategorizer;
import org.minttwo.data.dataclients.AccountClient;
import org.minttwo.data.dataclients.AccountTransactionClient;
import org.minttwo.data.models.AccountModel;
import org.minttwo.data.models.AccountTransactionModel;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AccountService {
    private final AccountClient accountClient;
    private final AccountTransactionClient accountTransactionClient;
    private final TransactionCategorizer transactionCategorizer;

    public AccountService(AccountClient accountClient, AccountTransactionClient accountTransactionClient,
                          TransactionCategorizer transactionCategorizer) {
        this.accountClient = accountClient;
        this.accountTransactionClient = accountTransactionClient;
        this.transactionCategorizer = transactionCategorizer;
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
}