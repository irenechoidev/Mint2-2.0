package org.minttwo.controllers.adapters;

import lombok.NonNull;
import org.minttwo.data.models.internal.DetectedSubscription;
import org.minttwo.data.models.AccountModel;
import org.minttwo.data.models.AccountTransactionModel;
import org.minttwo.generated.api.AccountDto;
import org.minttwo.generated.api.AccountTransactionDto;
import org.minttwo.generated.api.CreateAccountDto;
import org.minttwo.generated.api.CreateAccountTransactionDto;
import org.minttwo.generated.api.SubscriptionDto;

public class AccountAdapter {
    @NonNull
    public AccountDto toAccountDto(@NonNull AccountModel accountModel) {
        return new AccountDto(accountModel.getId(), accountModel.getUserId(),
                accountModel.getName(), accountModel.getBalance());
    }

    @NonNull
    public AccountModel toCreateAccountModel(@NonNull CreateAccountDto createAccountDto) {
        return AccountModel.builder()
                .userId(createAccountDto.getUserId())
                .name(createAccountDto.getName())
                .build();
    }

    @NonNull
    public AccountTransactionDto toAccountTransactionDto(@NonNull AccountTransactionModel accountTransactionModel) {
        AccountTransactionDto dto = new AccountTransactionDto(
                accountTransactionModel.getId(), accountTransactionModel.getAccountId(),
                accountTransactionModel.getTitle(), accountTransactionModel.getAmount());
        dto.setCategory(accountTransactionModel.getCategory());
        return dto;
    }

    @NonNull
    public SubscriptionDto toSubscriptionDto(@NonNull DetectedSubscription subscription) {
        SubscriptionDto dto = new SubscriptionDto(subscription.getTitle(), subscription.getAmount(), subscription.getMonthlyCount());
        dto.setCategory(subscription.getCategory());
        return dto;
    }

    @NonNull
    public AccountTransactionModel toCreateAccountTransactionModel(
            @NonNull CreateAccountTransactionDto createAccountTransactionDto) {
        return AccountTransactionModel.builder()
                .accountId(createAccountTransactionDto.getAccountId())
                .title(createAccountTransactionDto.getTitle())
                .amount(createAccountTransactionDto.getAmount())
                .build();
    }
}