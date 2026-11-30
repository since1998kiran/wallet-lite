package com.kiran.walletlite.ui.statement;

import com.kiran.walletlite.domain.model.Account;
import com.kiran.walletlite.domain.model.Transaction;

import java.util.List;

public final class StatementResult {
    private final String accountName;
    private final String formattedBalance;
    private final List<Transaction> transactions;

    public StatementResult(String accountName, String formattedBalance, List<Transaction> transactions) {
        this.accountName = accountName;
        this.formattedBalance = formattedBalance;
        this.transactions = transactions;
    }

    public String getAccountName() {
        return accountName;
    }

    public String getFormattedBalance() {
        return formattedBalance;
    }

    public List<Transaction> getTransactions() {
        return transactions;
    }
}