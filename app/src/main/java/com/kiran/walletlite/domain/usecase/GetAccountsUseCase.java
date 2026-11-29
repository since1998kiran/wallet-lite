package com.kiran.walletlite.domain.usecase;

import com.kiran.walletlite.domain.model.Account;
import com.kiran.walletlite.domain.repository.WalletRepository;

import java.util.List;

public final class GetAccountsUseCase {
    private final WalletRepository walletRepository;

    public GetAccountsUseCase(WalletRepository walletRepository) {
        this.walletRepository = walletRepository;
    }

    public List<Account> execute() {
        return walletRepository.getAccounts();
    }
}