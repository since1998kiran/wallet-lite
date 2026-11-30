package com.kiran.walletlite.data.wallet;

import com.kiran.walletlite.domain.model.Account;
import com.kiran.walletlite.domain.model.Transaction;
import com.kiran.walletlite.domain.repository.WalletRepository;

import java.util.List;

public final class WalletRepositoryImpl implements WalletRepository {
    private final WalletDataSource dataSource;

    public WalletRepositoryImpl(WalletDataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public List<Account> getAccounts() {
        return dataSource.getAccounts();
    }

    @Override
    public Account getAccount(String accountId) {
        return dataSource.getAccount(accountId);
    }

    @Override
    public List<Transaction> getStatement(String accountId) {
        return dataSource.getTransactions(accountId);
    }

    @Override
    public List<Transaction> getTransactions(String accountId) {
        return dataSource.getTransactions(accountId);
    }
}