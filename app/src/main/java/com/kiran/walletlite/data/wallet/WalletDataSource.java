package com.kiran.walletlite.data.wallet;

import com.kiran.walletlite.domain.model.Account;
import com.kiran.walletlite.domain.model.Transaction;

import java.util.List;

public interface WalletDataSource {
    List<Account> getAccounts();
    Account getAccount(String accountId);
    List<Transaction> getTransactions(String accountId);
}