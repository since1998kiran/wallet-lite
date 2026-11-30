package com.kiran.walletlite.domain.usecase;

import com.kiran.walletlite.domain.model.Account;
import com.kiran.walletlite.domain.repository.WalletRepository;

public final class GetAccountUseCase {
    private final WalletRepository walletRepository;

    public GetAccountUseCase(WalletRepository walletRepository) {
        this.walletRepository = walletRepository;
    }

    public Account execute(String accountId) {
        Account account = walletRepository.getAccount(accountId);
        if (account == null) {
            throw new AccountNotFoundException(accountId);
        }
        return account;
    }
}