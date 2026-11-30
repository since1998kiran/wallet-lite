package com.kiran.walletlite.data.wallet;

import com.kiran.walletlite.domain.model.Account;
import com.kiran.walletlite.domain.model.Transaction;
import com.kiran.walletlite.domain.model.TransactionType;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Currency;
import java.util.List;

public final class InMemoryWalletDataSource implements WalletDataSource {
    private final List<Account> accounts;
    private final List<Transaction> transactions;

    public InMemoryWalletDataSource(Clock clock) {
        Instant now = clock.instant();

        Currency usd = Currency.getInstance("USD");
        Currency eur = Currency.getInstance("EUR");
        Currency sgd = Currency.getInstance("SGD");

        accounts = List.of(
                new Account("acc_usd", "USD Checking", usd, new BigDecimal("12450.00")),
                new Account("acc_eur", "EUR Savings", eur, new BigDecimal("4820.00")),
                new Account("acc_sgd", "SGD Current", sgd, new BigDecimal("8250.00"))
        );

        List<Transaction> txList = new ArrayList<>();

        txList.add(new Transaction("tx_1", "acc_usd", TransactionType.PAYMENT,
                new BigDecimal("120.00"), usd, new BigDecimal("12450.00"),
                now.minusSeconds(86400 * 1), "Payment"));

        txList.add(new Transaction("tx_2", "acc_usd", TransactionType.DEPOSIT,
                new BigDecimal("500.00"), usd, new BigDecimal("12570.00"),
                now.minusSeconds(86400 * 3), "Deposit"));

        txList.add(new Transaction("tx_3", "acc_usd", TransactionType.PAYMENT,
                new BigDecimal("80.00"), usd, new BigDecimal("12070.00"),
                now.minusSeconds(86400 * 7), "Payment"));

        txList.add(new Transaction("tx_4", "acc_usd", TransactionType.DEPOSIT,
                new BigDecimal("5000.00"), usd, new BigDecimal("12150.00"),
                now.minusSeconds(86400 * 35), "Older deposit"));

        txList.add(new Transaction("tx_5", "acc_usd", TransactionType.DEPOSIT,
                new BigDecimal("7150.00"), usd, new BigDecimal("7150.00"),
                now.minusSeconds(86400 * 45), "Initial deposit"));

        txList.add(new Transaction("tx_6", "acc_eur", TransactionType.DEPOSIT,
                new BigDecimal("2000.00"), eur, new BigDecimal("2000.00"),
                now.minusSeconds(86400 * 45), "Initial deposit (older than 30 days)"));

        txList.add(new Transaction("tx_7", "acc_eur", TransactionType.DEPOSIT,
                new BigDecimal("1000.00"), eur, new BigDecimal("3000.00"),
                now.minusSeconds(86400 * 10), "Deposit"));

        txList.add(new Transaction("tx_8", "acc_eur", TransactionType.DEPOSIT,
                new BigDecimal("1000.00"), eur, new BigDecimal("4000.00"),
                now.minusSeconds(86400 * 5), "Deposit"));

        txList.add(new Transaction("tx_9", "acc_eur", TransactionType.DEPOSIT,
                new BigDecimal("820.00"), eur, new BigDecimal("4820.00"),
                now.minusSeconds(86400 * 1), "Deposit"));

        txList.add(new Transaction("tx_10", "acc_sgd", TransactionType.DEPOSIT,
                new BigDecimal("8250.00"), sgd, new BigDecimal("8250.00"),
                now.minusSeconds(86400 * 45), "Initial deposit (older than 30 days)"));

        transactions = Collections.unmodifiableList(txList);
    }

    @Override
    public List<Account> getAccounts() {
        return accounts;
    }

    @Override
    public Account getAccount(String accountId) {
        for (Account account : accounts) {
            if (account.getId().equals(accountId)) {
                return account;
            }
        }
        return null;
    }

    @Override
    public List<Transaction> getTransactions(String accountId) {
        List<Transaction> result = new ArrayList<>();
        for (Transaction tx : transactions) {
            if (tx.getAccountId().equals(accountId)) {
                result.add(tx);
            }
        }
        return Collections.unmodifiableList(result);
    }
}