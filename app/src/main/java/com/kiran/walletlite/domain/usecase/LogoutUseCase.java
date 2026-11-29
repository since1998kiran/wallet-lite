package com.kiran.walletlite.domain.usecase;

import com.kiran.walletlite.domain.repository.AuthRepository;

public final class LogoutUseCase {
    private final AuthRepository authRepository;

    public LogoutUseCase(AuthRepository authRepository) {
        this.authRepository = authRepository;
    }

    public void execute() {
        authRepository.logout();
    }
}