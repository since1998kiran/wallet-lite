package com.kiran.walletlite.data.wallet;

import com.kiran.walletlite.domain.model.Account;
import com.kiran.walletlite.domain.model.Transaction;
import com.kiran.walletlite.domain.repository.WalletRepository;

import java.util.Collections;
import java.util.List;

public final class FakeWalletRepository implements WalletRepository {
    private List<Account> accounts = Collections.emptyList();
    private boolean shouldThrow = false;

    public void setAccounts(List<Account> accounts) {
        this.accounts = accounts;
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
        return Collections.emptyList();
    }
}