package com.kiran.walletlite.data.wallet;

import com.kiran.walletlite.domain.model.Account;
import com.kiran.walletlite.domain.model.Transaction;
import com.kiran.walletlite.domain.model.TransactionType;
import org.junit.Before;
import org.junit.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Currency;
import java.util.List;

import static org.junit.Assert.*;

public class InMemoryWalletDataSourceTest {
    private InMemoryWalletDataSource dataSource;
    private Clock fixedClock;

    @Before
    public void setUp() {
        fixedClock = Clock.fixed(Instant.parse("2024-01-15T12:00:00Z"), java.time.ZoneOffset.UTC);
        dataSource = new InMemoryWalletDataSource(fixedClock);
    }

    @Test
    public void getAccounts_returnsThreeAccountsWithCorrectBalances() {
        List<Account> accounts = dataSource.getAccounts();

        assertEquals(3, accounts.size());

        Account usd = findAccount(accounts, "acc_usd");
        Account eur = findAccount(accounts, "acc_eur");
        Account sgd = findAccount(accounts, "acc_sgd");

        assertNotNull(usd);
        assertNotNull(eur);
        assertNotNull(sgd);

        assertEquals(new BigDecimal("12450.00"), usd.getBalance());
        assertEquals(new BigDecimal("4820.00"), eur.getBalance());
        assertEquals(new BigDecimal("8250.00"), sgd.getBalance());

        assertEquals(Currency.getInstance("USD"), usd.getCurrency());
        assertEquals(Currency.getInstance("EUR"), eur.getCurrency());
        assertEquals(Currency.getInstance("SGD"), sgd.getCurrency());
    }

    @Test
    public void eachAccountBalanceEqualsNewestTransactionBalanceAfter() {
        List<Account> accounts = dataSource.getAccounts();

        for (Account account : accounts) {
            List<Transaction> txs = dataSource.getTransactions(account.getId());
            assertFalse("Account " + account.getId() + " has no transactions", txs.isEmpty());

            Transaction newest = txs.stream()
                    .max((a, b) -> a.getTimestamp().compareTo(b.getTimestamp()))
                    .orElseThrow();

            assertEquals("Account " + account.getId() + " balance != newest balanceAfter",
                    account.getBalance(), newest.getBalanceAfter());
        }
    }

    @Test
    public void balanceAfterChain_isConsistentForAllAccounts() {
        List<Account> accounts = dataSource.getAccounts();

        for (Account account : accounts) {
            List<Transaction> txs = new ArrayList<>(dataSource.getTransactions(account.getId()));
            txs.sort((a, b) -> a.getTimestamp().compareTo(b.getTimestamp()));

            for (int i = 0; i < txs.size(); i++) {
                Transaction tx = txs.get(i);
                BigDecimal expectedBalanceAfter;
                if (i == 0) {
                    expectedBalanceAfter = tx.getType() == TransactionType.DEPOSIT
                            ? tx.getAmount()
                            : tx.getAmount().negate();
                } else {
                    Transaction previous = txs.get(i - 1);
                    if (tx.getType() == TransactionType.DEPOSIT) {
                        expectedBalanceAfter = previous.getBalanceAfter().add(tx.getAmount());
                    } else {
                        expectedBalanceAfter = previous.getBalanceAfter().subtract(tx.getAmount());
                    }
                }
                assertEquals("Transaction " + tx.getId() + " balanceAfter chain broken",
                        expectedBalanceAfter, tx.getBalanceAfter());
            }
        }
    }

    @Test
    public void sgdAccount_hasNoTransactionsWithin30Days() {
        Account sgd = findAccount(dataSource.getAccounts(), "acc_sgd");
        List<Transaction> txs = dataSource.getTransactions(sgd.getId());

        Instant thirtyDaysAgo = fixedClock.instant().minus(30, ChronoUnit.DAYS);
        long countWithin30Days = txs.stream()
                .filter(tx -> !tx.getTimestamp().isBefore(thirtyDaysAgo))
                .count();

        assertEquals("SGD account should have no transactions within 30 days", 0, countWithin30Days);
    }

    @Test
    public void usdAccount_hasTransactionsWithin30Days() {
        Account usd = findAccount(dataSource.getAccounts(), "acc_usd");
        List<Transaction> txs = dataSource.getTransactions(usd.getId());

        Instant thirtyDaysAgo = fixedClock.instant().minus(30, ChronoUnit.DAYS);
        long countWithin30Days = txs.stream()
                .filter(tx -> !tx.getTimestamp().isBefore(thirtyDaysAgo))
                .count();

        assertTrue("USD account should have transactions within 30 days", countWithin30Days > 0);
    }

    @Test
    public void eurAccount_hasTransactionsWithin30Days() {
        Account eur = findAccount(dataSource.getAccounts(), "acc_eur");
        List<Transaction> txs = dataSource.getTransactions(eur.getId());

        Instant thirtyDaysAgo = fixedClock.instant().minus(30, ChronoUnit.DAYS);
        long countWithin30Days = txs.stream()
                .filter(tx -> !tx.getTimestamp().isBefore(thirtyDaysAgo))
                .count();

        assertTrue("EUR account should have transactions within 30 days", countWithin30Days > 0);
    }

    @Test
    public void usdAccount_hasTransactionsOlderThan30Days() {
        Account usd = findAccount(dataSource.getAccounts(), "acc_usd");
        List<Transaction> txs = dataSource.getTransactions(usd.getId());

        Instant thirtyDaysAgo = fixedClock.instant().minus(30, ChronoUnit.DAYS);
        long countOlderThan30Days = txs.stream()
                .filter(tx -> tx.getTimestamp().isBefore(thirtyDaysAgo))
                .count();

        assertTrue("USD account should have transactions older than 30 days", countOlderThan30Days > 0);
    }

    @Test
    public void eurAccount_hasTransactionsOlderThan30Days() {
        Account eur = findAccount(dataSource.getAccounts(), "acc_eur");
        List<Transaction> txs = dataSource.getTransactions(eur.getId());

        Instant thirtyDaysAgo = fixedClock.instant().minus(30, ChronoUnit.DAYS);
        long countOlderThan30Days = txs.stream()
                .filter(tx -> tx.getTimestamp().isBefore(thirtyDaysAgo))
                .count();

        assertTrue("EUR account should have transactions older than 30 days", countOlderThan30Days > 0);
    }

    @Test
    public void sgdAccount_allTransactionsOlderThan30Days() {
        Account sgd = findAccount(dataSource.getAccounts(), "acc_sgd");
        List<Transaction> txs = dataSource.getTransactions(sgd.getId());

        Instant thirtyDaysAgo = fixedClock.instant().minus(30, ChronoUnit.DAYS);
        long countOlderThan30Days = txs.stream()
                .filter(tx -> tx.getTimestamp().isBefore(thirtyDaysAgo))
                .count();

        assertEquals("All SGD transactions should be older than 30 days", txs.size(), countOlderThan30Days);
    }

    private Account findAccount(List<Account> accounts, String id) {
        for (Account account : accounts) {
            if (account.getId().equals(id)) {
                return account;
            }
        }
        return null;
    }
}