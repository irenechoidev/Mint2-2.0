package org.minttwo.controllers;

import org.minttwo.controllers.adapters.AccountAdapter;
import org.minttwo.data.models.AccountModel;
import org.minttwo.data.models.AccountTransactionModel;
import org.minttwo.generated.api.AccountDto;
import org.minttwo.generated.api.AccountTransactionDto;
import org.minttwo.generated.api.AccountsApi;
import org.minttwo.generated.api.CreateAccountDto;
import org.minttwo.generated.api.CreateAccountTransactionDto;
import org.minttwo.data.models.internal.DetectedSubscription;
import org.minttwo.data.models.MonthlySummaryModel;
import org.minttwo.generated.api.GetAccountResponseDto;
import org.minttwo.generated.api.GetAccountTransactionResponseDto;
import org.minttwo.generated.api.GetMonthlySummaryResponseDto;
import org.minttwo.generated.api.ListAccountTransactionsResponseDto;
import org.minttwo.generated.api.ListAccountsResponseDto;
import org.minttwo.generated.api.AgentRequestDto;
import org.minttwo.generated.api.AgentResponseDto;
import org.minttwo.generated.api.ListSubscriptionsResponseDto;
import org.minttwo.generated.api.SubscriptionDto;
import org.minttwo.services.AccountService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class AccountController implements AccountsApi {
    private final AccountService accountService;
    private final AccountAdapter accountAdapter;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
        this.accountAdapter = new AccountAdapter();
    }

    @Override
    public ResponseEntity<GetAccountResponseDto> getAccount(String id) {
        AccountModel accountModel = accountService.getAccount(id);
        AccountDto accountDto = accountAdapter.toAccountDto(accountModel);
        return ResponseEntity.ok(new GetAccountResponseDto(accountDto));
    }

    @Override
    public ResponseEntity<ListAccountsResponseDto> listAccounts(String userId) {
        List<AccountModel> accounts = accountService.listAccounts(userId);
        List<AccountDto> accountDtos = accounts.stream().map(accountAdapter::toAccountDto).toList();
        return ResponseEntity.ok(new ListAccountsResponseDto(accountDtos));
    }

    @Override
    public ResponseEntity<Void> createAccount(CreateAccountDto createAccountDto) {
        AccountModel accountModel = accountAdapter.toCreateAccountModel(createAccountDto);
        accountService.createAccount(accountModel);
        return ResponseEntity.ok().build();
    }

    @Override
    public ResponseEntity<GetAccountTransactionResponseDto> getAccountTransaction(String id) {
        AccountTransactionModel model = accountService.getAccountTransaction(id);
        AccountTransactionDto dto = accountAdapter.toAccountTransactionDto(model);
        return ResponseEntity.ok(new GetAccountTransactionResponseDto(dto));
    }

    @Override
    public ResponseEntity<ListAccountTransactionsResponseDto> listAccountTransactions(String accountId) {
        List<AccountTransactionModel> transactions = accountService.listAccountTransactions(accountId);
        List<AccountTransactionDto> dtos = transactions.stream().map(accountAdapter::toAccountTransactionDto).toList();
        return ResponseEntity.ok(new ListAccountTransactionsResponseDto(dtos));
    }

    @Override
    public ResponseEntity<Void> createAccountTransaction(CreateAccountTransactionDto createAccountTransactionDto) {
        AccountTransactionModel model = accountAdapter.toCreateAccountTransactionModel(createAccountTransactionDto);
        accountService.createAccountTransaction(model);
        return ResponseEntity.ok().build();
    }

    @Override
    public ResponseEntity<ListSubscriptionsResponseDto> listSubscriptions(String accountId) {
        List<DetectedSubscription> subscriptions = accountService.listSubscriptions(accountId);
        List<SubscriptionDto> dtos = subscriptions.stream().map(accountAdapter::toSubscriptionDto).toList();
        return ResponseEntity.ok(new ListSubscriptionsResponseDto(dtos));
    }

    @Override
    public ResponseEntity<AgentResponseDto> askAgent(String accountId, AgentRequestDto agentRequestDto) {
        String answer = accountService.askAgent(accountId, agentRequestDto.getQuestion());
        return ResponseEntity.ok(new AgentResponseDto(answer));
    }

    @Override
    public ResponseEntity<GetMonthlySummaryResponseDto> getMonthlySummary(String accountId, String month) {
        MonthlySummaryModel summary = accountService.getMonthlySummary(accountId, month);
        GetMonthlySummaryResponseDto dto = new GetMonthlySummaryResponseDto(
                summary.getAccountId(), summary.getMonth(), summary.getSummary());
        return ResponseEntity.ok(dto);
    }
}