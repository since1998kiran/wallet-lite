package com.kiran.walletlite.domain.repository;

import com.kiran.walletlite.domain.model.Account;
import com.kiran.walletlite.domain.model.Transaction;

import java.util.List;

public interface WalletRepository {
    List<Account> getAccounts();
    Account getAccount(String accountId);
    List<Transaction> getStatement(String accountId);
    List<Transaction> getTransactions(String accountId);
}