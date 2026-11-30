package com.kiran.walletlite.domain.usecase;

import com.kiran.walletlite.domain.model.Transaction;
import com.kiran.walletlite.domain.repository.WalletRepository;

import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class GetStatementUseCase {
    private static final int STATEMENT_DAYS = 30;

    private final WalletRepository walletRepository;
    private final Clock clock;

    public GetStatementUseCase(WalletRepository walletRepository, Clock clock) {
        this.walletRepository = walletRepository;
        this.clock = clock;
    }

    public List<Transaction> execute(String accountId) {
        List<Transaction> allTransactions = walletRepository.getStatement(accountId);
        Instant cutoff = clock.instant().minus(STATEMENT_DAYS, ChronoUnit.DAYS);

        List<Transaction> filtered = new ArrayList<>();
        for (Transaction tx : allTransactions) {
            if (!tx.getTimestamp().isBefore(cutoff)) {
                filtered.add(tx);
            }
        }

        filtered.sort(Comparator
                .comparing(Transaction::getTimestamp)
                .reversed()
                .thenComparing(Transaction::getId, Comparator.reverseOrder()));
        return Collections.unmodifiableList(filtered);
    }
}