package org.minttwo.data.dataclients;

import lombok.NonNull;
import org.minttwo.data.DataClient;
import org.minttwo.data.Db;
import org.minttwo.data.exception.NotFoundException;
import org.minttwo.data.models.AccountModel;
import org.minttwo.data.validators.AccountValidator;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class AccountClient extends DataClient<AccountModel> {
    private final AccountValidator validator;

    public AccountClient(Db db) {
        super(db, AccountModel.class);
        this.validator = new AccountValidator();
    }

    public void create(@NonNull AccountModel accountModel) {
        validator.validate(accountModel);

        accountModel.setId(UUID.randomUUID().toString());
        accountModel.setBalance(0.0);
        accountModel.setCreatedAt(LocalDateTime.now());
        accountModel.setUpdatedAt(LocalDateTime.now());

        this.insert(accountModel);
    }

    public void update(@NonNull AccountModel accountModel) {
        super.update(accountModel);
    }

    public AccountModel loadById(@NonNull String id) {
        AccountModel accountModel = this.getById(id);

        if (accountModel == null) {
            throw new NotFoundException(String.format("Account with id %s not found", id), null);
        }

        return accountModel;
    }

    public List<AccountModel> loadByUserId(@NonNull String userId) {
        return this.getByField("userId", userId);
    }

    public List<AccountModel> loadAll() {
        return this.getAll();
    }
}