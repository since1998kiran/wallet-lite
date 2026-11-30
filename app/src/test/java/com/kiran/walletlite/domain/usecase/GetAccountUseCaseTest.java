package com.kiran.walletlite.domain.usecase;

import com.kiran.walletlite.data.wallet.FakeWalletRepository;
import com.kiran.walletlite.domain.model.Account;
import com.kiran.walletlite.domain.repository.WalletRepository;
import org.junit.Before;
import org.junit.Test;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.List;

import static org.junit.Assert.*;

public class GetAccountUseCaseTest {
    private FakeWalletRepository fakeRepository;
    private GetAccountUseCase getAccountUseCase;

    @Before
    public void setUp() {
        fakeRepository = new FakeWalletRepository();
        getAccountUseCase = new GetAccountUseCase(fakeRepository);
    }

    @Test
    public void execute_existingAccount_returnsAccount() {
        Currency usd = Currency.getInstance("USD");
        Account account = new Account("acc_usd", "USD Checking", usd, new BigDecimal("12450.00"));
        fakeRepository.setAccounts(List.of(account));

        Account result = getAccountUseCase.execute("acc_usd");

        assertNotNull(result);
        assertEquals("acc_usd", result.getId());
        assertEquals("USD Checking", result.getName());
    }

    @Test
    public void execute_unknownId_throwsAccountNotFoundException() {
        fakeRepository.setAccounts(List.of());

        try {
            getAccountUseCase.execute("unknown_id");
            fail("Expected AccountNotFoundException");
        } catch (AccountNotFoundException e) {
            assertEquals("Account not found: unknown_id", e.getMessage());
        }
    }

    @Test
    public void execute_repositoryThrows_propagatesException() {
        fakeRepository.setShouldThrow(true);

        try {
            getAccountUseCase.execute("acc_usd");
            fail("Expected RuntimeException");
        } catch (RuntimeException e) {
            assertEquals("Repository error", e.getMessage());
        }
    }
}