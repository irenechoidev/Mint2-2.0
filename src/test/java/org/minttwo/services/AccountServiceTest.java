package org.minttwo.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.minttwo.agent.categorizer.TransactionCategorizer;
import org.minttwo.data.dataclients.AccountClient;
import org.minttwo.data.dataclients.AccountTransactionClient;
import org.minttwo.data.dataclients.MonthlySummaryClient;
import org.minttwo.data.exception.NotFoundException;
import org.minttwo.data.models.AccountModel;
import org.minttwo.data.models.AccountTransactionModel;
import org.minttwo.data.models.MonthlySummaryModel;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AccountServiceTest {
    @Mock
    private AccountClient accountClient;

    @Mock
    private AccountTransactionClient accountTransactionClient;

    @Mock
    private MonthlySummaryClient monthlySummaryClient;

    @Mock
    private TransactionCategorizer transactionCategorizer;

    @InjectMocks
    private AccountService subject;

    @Captor
    private ArgumentCaptor<AccountModel> accountModelCaptor;

    @Captor
    private ArgumentCaptor<AccountTransactionModel> accountTransactionModelCaptor;

    @Test
    void testCreateAccount() {
        AccountModel accountModel = AccountModel.builder()
                .userId("user-id-123")
                .name("My Wallet")
                .build();

        subject.createAccount(accountModel);
        verify(accountClient, times(1)).create(accountModelCaptor.capture());

        assertThat(accountModelCaptor.getValue().getUserId()).isEqualTo("user-id-123");
        assertThat(accountModelCaptor.getValue().getName()).isEqualTo("My Wallet");
    }

    @Test
    void testGetAccount() {
        when(accountClient.loadById("account-id-789")).thenReturn(AccountModel.builder()
                .id("account-id-789")
                .userId("user-id-123")
                .balance(500.0)
                .build());

        AccountModel result = subject.getAccount("account-id-789");

        assertThat(result.getId()).isEqualTo("account-id-789");
        assertThat(result.getBalance()).isEqualTo(500.0);
    }

    @Test
    void testGetAccount_404() {
        when(accountClient.loadById(anyString()))
                .thenThrow(new NotFoundException("Account with id account-id-789 not found", null));

        assertThatThrownBy(() -> subject.getAccount("account-id-789"))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Account with id account-id-789 not found");
    }

    @Test
    void testListAccounts() {
        when(accountClient.loadByUserId("user-id-123")).thenReturn(List.of(
                AccountModel.builder().id("account-id-1").build(),
                AccountModel.builder().id("account-id-2").build()
        ));

        List<AccountModel> result = subject.listAccounts("user-id-123");
        assertThat(result).hasSize(2);
    }

    @Test
    void testCreateAccountTransaction_updatesBalance() {
        when(accountClient.loadById("this-is-account-id")).thenReturn(AccountModel.builder()
                .id("this-is-account-id")
                .balance(233.20)
                .userId("i-am-user-999")
                .build());
        when(transactionCategorizer.categorize("Uber Eats")).thenReturn("Food & Drink");

        AccountTransactionModel transactionModel = AccountTransactionModel.builder()
                .accountId("this-is-account-id")
                .title("Uber Eats")
                .amount(11.29)
                .build();

        subject.createAccountTransaction(transactionModel);

        verify(accountClient, times(1)).update(accountModelCaptor.capture());
        verify(accountTransactionClient, times(1)).create(accountTransactionModelCaptor.capture());

        assertThat(accountModelCaptor.getValue().getBalance()).isEqualTo(221.91);
        assertThat(accountTransactionModelCaptor.getValue().getCategory()).isEqualTo("Food & Drink");
    }

    @Test
    void testCreateAccountTransaction_404() {
        when(accountClient.loadById(anyString()))
                .thenThrow(new NotFoundException("Account with id this-is-account-id not found", null));

        assertThatThrownBy(() -> subject.createAccountTransaction(
                AccountTransactionModel.builder()
                        .accountId("this-is-account-id")
                        .amount(11.29)
                        .build()))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Account with id this-is-account-id not found");
    }

    @Test
    void testGetAccountTransaction() {
        when(accountTransactionClient.loadById("tx-id-123")).thenReturn(AccountTransactionModel.builder()
                .id("tx-id-123")
                .title("Netflix")
                .amount(15.99)
                .build());

        AccountTransactionModel result = subject.getAccountTransaction("tx-id-123");
        assertThat(result.getId()).isEqualTo("tx-id-123");
        assertThat(result.getAmount()).isEqualTo(15.99);
    }

    @Test
    void testListAccountTransactions() {
        when(accountTransactionClient.loadByAccountId("account-id-1")).thenReturn(List.of(
                AccountTransactionModel.builder().id("tx-1").build(),
                AccountTransactionModel.builder().id("tx-2").build()
        ));

        List<AccountTransactionModel> result = subject.listAccountTransactions("account-id-1");
        assertThat(result).hasSize(2);
    }

    @Test
    void testGetMonthlySummary() {
        when(monthlySummaryClient.loadByAccountIdAndMonth("account-id-1", "2026-11")).thenReturn(
                MonthlySummaryModel.builder()
                        .accountId("account-id-1")
                        .month("2026-11")
                        .summary("You spent $200 on food.")
                        .build()
        );

        MonthlySummaryModel result = subject.getMonthlySummary("account-id-1", "2026-11");
        assertThat(result.getSummary()).isEqualTo("You spent $200 on food.");
    }

    @Test
    void testGetMonthlySummary_404() {
        when(monthlySummaryClient.loadByAccountIdAndMonth(anyString(), anyString())).thenReturn(null);

        assertThatThrownBy(() -> subject.getMonthlySummary("account-id-1", "2026-11"))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("No summary found for account account-id-1 and month 2026-11");
    }
}