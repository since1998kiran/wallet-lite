package com.kiran.walletlite.domain.usecase;

import com.kiran.walletlite.data.wallet.FakeWalletRepository;
import com.kiran.walletlite.domain.model.Transaction;
import com.kiran.walletlite.domain.model.TransactionType;
import com.kiran.walletlite.domain.repository.WalletRepository;
import org.junit.Before;
import org.junit.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Currency;
import java.util.List;

import static org.junit.Assert.*;

public class GetStatementUseCaseTest {
    private FakeWalletRepository fakeRepository;
    private GetStatementUseCase getStatementUseCase;
    private Clock fixedClock;

    @Before
    public void setUp() {
        fixedClock = Clock.fixed(Instant.parse("2026-08-15T12:00:00Z"), java.time.ZoneOffset.UTC);
        fakeRepository = new FakeWalletRepository();
        getStatementUseCase = new GetStatementUseCase(fakeRepository, fixedClock);
    }

    @Test
    public void execute_transactionInsideWindow_included() {
        Currency usd = Currency.getInstance("USD");
        Instant now = fixedClock.instant();
        fakeRepository.setTransactions(List.of(
                new Transaction("tx_1", "acc_usd", TransactionType.DEPOSIT,
                        new BigDecimal("500.00"), usd, new BigDecimal("500.00"),
                        now.minus(5, ChronoUnit.DAYS), "Deposit")
        ));

        List<Transaction> result = getStatementUseCase.execute("acc_usd");

        assertEquals(1, result.size());
        assertEquals("tx_1", result.get(0).getId());
    }

    @Test
    public void execute_transactionExactlyOnBoundary_included() {
        Currency usd = Currency.getInstance("USD");
        Instant now = fixedClock.instant();
        Instant cutoff = now.minus(30, ChronoUnit.DAYS);
        fakeRepository.setTransactions(List.of(
                new Transaction("tx_1", "acc_usd", TransactionType.DEPOSIT,
                        new BigDecimal("500.00"), usd, new BigDecimal("500.00"),
                        cutoff, "Deposit")
        ));

        List<Transaction> result = getStatementUseCase.execute("acc_usd");

        assertEquals(1, result.size());
        assertEquals("tx_1", result.get(0).getId());
    }

    @Test
    public void execute_transactionOneSecondBeforeBoundary_excluded() {
        Currency usd = Currency.getInstance("USD");
        Instant now = fixedClock.instant();
        Instant cutoff = now.minus(30, ChronoUnit.DAYS);
        fakeRepository.setTransactions(List.of(
                new Transaction("tx_1", "acc_usd", TransactionType.DEPOSIT,
                        new BigDecimal("500.00"), usd, new BigDecimal("500.00"),
                        cutoff.minusSeconds(1), "Deposit")
        ));

        List<Transaction> result = getStatementUseCase.execute("acc_usd");

        assertTrue(result.isEmpty());
    }

    @Test
    public void execute_resultIsNewestFirst() {
        Currency usd = Currency.getInstance("USD");
        Instant now = fixedClock.instant();
        fakeRepository.setTransactions(List.of(
                new Transaction("tx_old", "acc_usd", TransactionType.DEPOSIT,
                        new BigDecimal("100.00"), usd, new BigDecimal("100.00"),
                        now.minus(10, ChronoUnit.DAYS), "Old"),
                new Transaction("tx_new", "acc_usd", TransactionType.DEPOSIT,
                        new BigDecimal("200.00"), usd, new BigDecimal("300.00"),
                        now.minus(2, ChronoUnit.DAYS), "New"),
                new Transaction("tx_mid", "acc_usd", TransactionType.DEPOSIT,
                        new BigDecimal("150.00"), usd, new BigDecimal("150.00"),
                        now.minus(5, ChronoUnit.DAYS), "Mid")
        ));

        List<Transaction> result = getStatementUseCase.execute("acc_usd");

        assertEquals(3, result.size());
        assertEquals("tx_new", result.get(0).getId());
        assertEquals("tx_mid", result.get(1).getId());
        assertEquals("tx_old", result.get(2).getId());
    }

    @Test
    public void execute_equalTimestamps_stableOrderByIdDesc() {
        Currency usd = Currency.getInstance("USD");
        Instant now = fixedClock.instant();
        Instant sameTime = now.minus(5, ChronoUnit.DAYS);
        fakeRepository.setTransactions(List.of(
                new Transaction("tx_a", "acc_usd", TransactionType.DEPOSIT,
                        new BigDecimal("100.00"), usd, new BigDecimal("100.00"),
                        sameTime, "A"),
                new Transaction("tx_b", "acc_usd", TransactionType.DEPOSIT,
                        new BigDecimal("200.00"), usd, new BigDecimal("300.00"),
                        sameTime, "B"),
                new Transaction("tx_c", "acc_usd", TransactionType.DEPOSIT,
                        new BigDecimal("300.00"), usd, new BigDecimal("600.00"),
                        sameTime, "C")
        ));

        List<Transaction> result = getStatementUseCase.execute("acc_usd");

        assertEquals(3, result.size());
        // IDs in descending order for equal timestamps
        assertEquals("tx_c", result.get(0).getId());
        assertEquals("tx_b", result.get(1).getId());
        assertEquals("tx_a", result.get(2).getId());
    }

    @Test
    public void execute_emptyResult_returnsEmptyList() {
        fakeRepository.setTransactions(List.of());

        List<Transaction> result = getStatementUseCase.execute("acc_usd");

        assertTrue(result.isEmpty());
    }

    @Test
    public void execute_repositoryThrows_propagatesException() {
        fakeRepository.setShouldThrow(true);

        try {
            getStatementUseCase.execute("acc_usd");
            fail("Expected RuntimeException");
        } catch (RuntimeException e) {
            assertEquals("Repository error", e.getMessage());
        }
    }

    @Test
    public void execute_anotherAccountsTransactions_notMixedIn() {
        Currency usd = Currency.getInstance("USD");
        Instant now = fixedClock.instant();
        fakeRepository.setTransactions(List.of(
                new Transaction("tx_usd", "acc_usd", TransactionType.DEPOSIT,
                        new BigDecimal("500.00"), usd, new BigDecimal("500.00"),
                        now.minus(5, ChronoUnit.DAYS), "USD Deposit"),
                new Transaction("tx_eur", "acc_eur", TransactionType.DEPOSIT,
                        new BigDecimal("1000.00"), Currency.getInstance("EUR"), new BigDecimal("1000.00"),
                        now.minus(5, ChronoUnit.DAYS), "EUR Deposit")
        ));

        List<Transaction> result = getStatementUseCase.execute("acc_usd");

        assertEquals(1, result.size());
        assertEquals("tx_usd", result.get(0).getId());
    }
}