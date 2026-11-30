package com.kiran.walletlite.domain.usecase;

import com.kiran.walletlite.data.wallet.FakeWalletRepository;
import com.kiran.walletlite.domain.model.Account;
import com.kiran.walletlite.domain.model.Transaction;
import com.kiran.walletlite.domain.repository.WalletRepository;
import org.junit.Before;
import org.junit.Test;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.List;

import static org.junit.Assert.*;

public class GetAccountsUseCaseTest {
    private FakeWalletRepository fakeRepository;
    private GetAccountsUseCase getAccountsUseCase;

    @Before
    public void setUp() {
        fakeRepository = new FakeWalletRepository();
        getAccountsUseCase = new GetAccountsUseCase(fakeRepository);
    }

    @Test
    public void execute_returnsAllAccountsInOrder() {
        Currency usd = Currency.getInstance("USD");
        Currency eur = Currency.getInstance("EUR");
        Currency sgd = Currency.getInstance("SGD");

        Account usdAccount = new Account("acc_usd", "USD Checking", usd, new BigDecimal("12450.00"));
        Account eurAccount = new Account("acc_eur", "EUR Savings", eur, new BigDecimal("4820.00"));
        Account sgdAccount = new Account("acc_sgd", "SGD Current", sgd, new BigDecimal("8250.00"));

        fakeRepository.setAccounts(List.of(usdAccount, eurAccount, sgdAccount));

        List<Account> result = getAccountsUseCase.execute();

        assertEquals(3, result.size());
        assertEquals("acc_usd", result.get(0).getId());
        assertEquals("acc_eur", result.get(1).getId());
        assertEquals("acc_sgd", result.get(2).getId());
    }

    @Test
    public void execute_emptyRepository_returnsEmptyList() {
        fakeRepository.setAccounts(List.of());

        List<Account> result = getAccountsUseCase.execute();

        assertTrue(result.isEmpty());
    }

    @Test
    public void execute_repositoryThrows_propagatesException() {
        fakeRepository.setShouldThrow(true);

        try {
            getAccountsUseCase.execute();
            fail("Expected RuntimeException");
        } catch (RuntimeException e) {
            assertEquals("Repository error", e.getMessage());
        }
    }
}