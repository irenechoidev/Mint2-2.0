package org.minttwo.data.dataclients;

import lombok.NonNull;
import org.minttwo.data.DataClient;
import org.minttwo.data.Db;
import org.minttwo.data.exception.NotFoundException;
import org.minttwo.data.models.AccountTransactionModel;
import org.minttwo.data.validators.AccountTransactionValidator;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class AccountTransactionClient extends DataClient<AccountTransactionModel> {
    private final AccountTransactionValidator validator;

    public AccountTransactionClient(Db db) {
        super(db, AccountTransactionModel.class);
        this.validator = new AccountTransactionValidator();
    }

    public void create(@NonNull AccountTransactionModel accountTransactionModel) {
        validator.validate(accountTransactionModel);

        accountTransactionModel.setId(UUID.randomUUID().toString());
        accountTransactionModel.setCreatedAt(LocalDateTime.now());
        accountTransactionModel.setUpdatedAt(LocalDateTime.now());

        this.insert(accountTransactionModel);
    }

    public void update(@NonNull AccountTransactionModel accountTransactionModel) {
        super.update(accountTransactionModel);
    }

    public AccountTransactionModel loadById(@NonNull String id) {
        AccountTransactionModel accountTransaction = this.getById(id);

        if (accountTransaction == null) {
            throw new NotFoundException(String.format("AccountTransaction with id %s not found", id), null);
        }

        return accountTransaction;
    }

    public List<AccountTransactionModel> loadByAccountId(@NonNull String accountId) {
        return this.getByField("accountId", accountId);
    }
}