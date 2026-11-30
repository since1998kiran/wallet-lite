package com.kiran.walletlite.data.wallet;

import com.kiran.walletlite.domain.model.Account;
import com.kiran.walletlite.domain.model.Transaction;
import com.kiran.walletlite.domain.repository.WalletRepository;

import java.util.Collections;
import java.util.List;

public final class FakeWalletRepository implements WalletRepository {
    private List<Account> accounts = Collections.emptyList();
    private List<Transaction> transactions = Collections.emptyList();
    private boolean shouldThrow = false;

    public void setAccounts(List<Account> accounts) {
        this.accounts = accounts;
    }

    public void setTransactions(List<Transaction> transactions) {
        this.transactions = transactions;
    }

    public void setShouldThrow(boolean shouldThrow) {
        this.shouldThrow = shouldThrow;
    }

    @Override
    public List<Account> getAccounts() {
        if (shouldThrow) {
            throw new RuntimeException("Repository error");
        }
        return accounts;
    }

    @Override
    public Account getAccount(String accountId) {
        if (shouldThrow) {
            throw new RuntimeException("Repository error");
        }
        for (Account account : accounts) {
            if (account.getId().equals(accountId)) {
                return account;
            }
        }
        return null;
    }

    @Override
    public List<Transaction> getStatement(String accountId) {
        if (shouldThrow) {
            throw new RuntimeException("Repository error");
        }
        List<Transaction> result = new java.util.ArrayList<>();
        for (Transaction tx : transactions) {
            if (tx.getAccountId().equals(accountId)) {
                result.add(tx);
            }
        }
        return Collections.unmodifiableList(result);
    }

    @Override
    public List<Transaction> getTransactions(String accountId) {
        if (shouldThrow) {
            throw new RuntimeException("Repository error");
        }
        List<Transaction> result = new java.util.ArrayList<>();
        for (Transaction tx : transactions) {
            if (tx.getAccountId().equals(accountId)) {
                result.add(tx);
            }
        }
        return Collections.unmodifiableList(result);
    }
}