package org.minttwo.controllers;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.minttwo.data.exception.InvalidInputException;
import org.minttwo.data.exception.NotFoundException;
import org.minttwo.data.models.AccountTransactionModel;
import org.minttwo.data.models.AccountModel;
import org.minttwo.data.models.MonthlySummaryModel;
import org.minttwo.generated.api.AccountDto;
import org.minttwo.generated.api.AccountTransactionDto;
import org.minttwo.generated.api.CreateAccountDto;
import org.minttwo.generated.api.CreateAccountTransactionDto;
import org.minttwo.generated.api.GetAccountResponseDto;
import org.minttwo.generated.api.GetAccountTransactionResponseDto;
import org.minttwo.generated.api.GetMonthlySummaryResponseDto;
import org.minttwo.generated.api.ListAccountTransactionsResponseDto;
import org.minttwo.generated.api.ListAccountsResponseDto;
import org.minttwo.services.AccountService;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AccountControllerTest {
    @Mock
    private AccountService accountService;

    @InjectMocks
    private AccountController subject;

    @Captor
    private ArgumentCaptor<AccountModel> accountModelCaptor;

    @Captor
    private ArgumentCaptor<AccountTransactionModel> accountTransactionModelCaptor;

    @Test
    void testCreateAccount_200() {
        CreateAccountDto createAccountDto = new CreateAccountDto("this-is-user-id", "accountName");

        subject.createAccount(createAccountDto);
        verify(accountService, times(1)).createAccount(accountModelCaptor.capture());

        AccountModel accountModel = accountModelCaptor.getValue();
        assertThat(accountModel.getUserId()).isEqualTo("this-is-user-id");
        assertThat(accountModel.getName()).isEqualTo("accountName");
    }

    @Test
    void testCreateAccount_400() {
        CreateAccountDto createAccountDto = new CreateAccountDto("this-is-user-id", null);

        doThrow(new InvalidInputException("UserId is required and cannot be blank", null))
                .when(accountService).createAccount(any());

        assertThatThrownBy(() -> subject.createAccount(createAccountDto))
                .isInstanceOf(InvalidInputException.class)
                .hasMessage("UserId is required and cannot be blank");
    }

    @Test
    void testGetAccount_200() {
        when(accountService.getAccount(anyString())).thenReturn(AccountModel.builder()
                .id("account-id-789")
                .balance(233.20)
                .userId("i-am-user-999")
                .build());

        ResponseEntity<GetAccountResponseDto> response = subject.getAccount("account-id-789");
        AccountDto accountDto = Optional.ofNullable(response.getBody())
                .map(GetAccountResponseDto::getAccount)
                .orElse(null);

        assertNotNull(accountDto);
        assertThat(accountDto.getId()).isEqualTo("account-id-789");
        assertThat(accountDto.getBalance()).isEqualTo(233.20);
        assertThat(accountDto.getUserId()).isEqualTo("i-am-user-999");
    }

    @Test
    void testGetAccount_404() {
        when(accountService.getAccount(anyString()))
                .thenThrow(new NotFoundException("Account with id account-id-789 not found", null));

        assertThatThrownBy(() -> subject.getAccount("account-id-789"))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Account with id account-id-789 not found");
    }

    @Test
    void testListAccounts_200() {
        when(accountService.listAccounts(anyString())).thenReturn(List.of(
                AccountModel.builder().id("account-id-123").balance(2192.0).userId("i-am-user-999").build(),
                AccountModel.builder().id("account-id-345").balance(300.1).userId("i-am-user-999").build()
        ));

        ResponseEntity<ListAccountsResponseDto> response = subject.listAccounts("i-am-user-999");
        List<AccountDto> accountDtoList = Optional.ofNullable(response.getBody())
                .map(ListAccountsResponseDto::getAccounts)
                .orElse(Collections.emptyList());

        assertThat(accountDtoList).hasSize(2);
        assertThat(accountDtoList.getFirst().getId()).isEqualTo("account-id-123");
        assertThat(accountDtoList.getLast().getId()).isEqualTo("account-id-345");
    }

    @Test
    void testCreateAccountTransaction_200() {
        CreateAccountTransactionDto createAccountTransactionDto =
                new CreateAccountTransactionDto("this-is-account-id", "Uber Eats", 11.29);

        subject.createAccountTransaction(createAccountTransactionDto);
        verify(accountService, times(1)).createAccountTransaction(accountTransactionModelCaptor.capture());

        AccountTransactionModel model = accountTransactionModelCaptor.getValue();
        assertThat(model.getAccountId()).isEqualTo("this-is-account-id");
        assertThat(model.getTitle()).isEqualTo("Uber Eats");
        assertThat(model.getAmount()).isEqualTo(11.29);
    }

    @Test
    void testCreateAccountTransaction_400() {
        CreateAccountTransactionDto createAccountTransactionDto =
                new CreateAccountTransactionDto("this-is-account-id", null, 11.29);

        doThrow(new InvalidInputException("Title is required and cannot be blank", null))
                .when(accountService).createAccountTransaction(any());

        assertThatThrownBy(() -> subject.createAccountTransaction(createAccountTransactionDto))
                .isInstanceOf(InvalidInputException.class)
                .hasMessage("Title is required and cannot be blank");
    }

    @Test
    void testCreateAccountTransaction_404() {
        CreateAccountTransactionDto createAccountTransactionDto =
                new CreateAccountTransactionDto("this-is-account-id", null, 11.29);

        doThrow(new NotFoundException("Account with id this-is-account-id not found", null))
                .when(accountService).createAccountTransaction(any());

        assertThatThrownBy(() -> subject.createAccountTransaction(createAccountTransactionDto))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Account with id this-is-account-id not found");
    }

    @Test
    void testGetAccountTransaction_200() {
        when(accountService.getAccountTransaction(anyString())).thenReturn(AccountTransactionModel.builder()
                .id("transaction-id-ggg")
                .accountId("account-id-324")
                .title("Amazon Prime")
                .amount(10.49)
                .build());

        ResponseEntity<GetAccountTransactionResponseDto> response = subject.getAccountTransaction("transaction-id-ggg");
        AccountTransactionDto dto = Optional.ofNullable(response.getBody())
                .map(GetAccountTransactionResponseDto::getAccountTransaction)
                .orElse(null);

        assertNotNull(dto);
        assertThat(dto.getId()).isEqualTo("transaction-id-ggg");
        assertThat(dto.getAccountId()).isEqualTo("account-id-324");
        assertThat(dto.getTitle()).isEqualTo("Amazon Prime");
        assertThat(dto.getAmount()).isEqualTo(10.49);
    }

    @Test
    void testGetAccountTransaction_404() {
        when(accountService.getAccountTransaction(anyString()))
                .thenThrow(new NotFoundException("AccountTransaction with id transaction-id-ggg not found", null));

        assertThatThrownBy(() -> subject.getAccountTransaction("transaction-id-ggg"))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("AccountTransaction with id transaction-id-ggg not found");
    }

    @Test
    void testGetMonthlySummary_200() {
        when(accountService.getMonthlySummary("account-id-1", "2026-11")).thenReturn(
                MonthlySummaryModel.builder()
                        .accountId("account-id-1")
                        .month("2026-11")
                        .summary("You spent $200 on food.")
                        .build()
        );

        ResponseEntity<GetMonthlySummaryResponseDto> response = subject.getMonthlySummary("account-id-1", "2026-11");
        GetMonthlySummaryResponseDto dto = response.getBody();

        assertNotNull(dto);
        assertThat(dto.getAccountId()).isEqualTo("account-id-1");
        assertThat(dto.getMonth()).isEqualTo("2026-11");
        assertThat(dto.getSummary()).isEqualTo("You spent $200 on food.");
    }

    @Test
    void testGetMonthlySummary_404() {
        when(accountService.getMonthlySummary(anyString(), anyString()))
                .thenThrow(new NotFoundException("No summary found for account account-id-1 and month 2026-11", null));

        assertThatThrownBy(() -> subject.getMonthlySummary("account-id-1", "2026-11"))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("No summary found for account account-id-1 and month 2026-11");
    }

    @Test
    void testListAccountTransactions_200() {
        when(accountService.listAccountTransactions(anyString())).thenReturn(List.of(
                AccountTransactionModel.builder()
                        .id("transaction-id-223").accountId("this-is-account-id")
                        .title("Uber Eats").amount(40.5).build(),
                AccountTransactionModel.builder()
                        .id("transaction-id-999").accountId("this-is-account-id")
                        .title("Piano").amount(5100.99).build()
        ));

        ResponseEntity<ListAccountTransactionsResponseDto> response = subject.listAccountTransactions("this-is-account-id");
        List<AccountTransactionDto> dtoList = Optional.ofNullable(response.getBody())
                .map(ListAccountTransactionsResponseDto::getAccountTransactions)
                .orElse(Collections.emptyList());

        assertThat(dtoList).hasSize(2);
        assertThat(dtoList.getFirst().getTitle()).isEqualTo("Uber Eats");
        assertThat(dtoList.getLast().getTitle()).isEqualTo("Piano");
    }
}