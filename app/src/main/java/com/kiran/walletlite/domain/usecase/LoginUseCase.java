package com.kiran.walletlite.domain.usecase;

import com.kiran.walletlite.domain.model.Credentials;
import com.kiran.walletlite.domain.repository.AuthRepository;

public final class LoginUseCase {
    private final AuthRepository authRepository;

    public LoginUseCase(AuthRepository authRepository) {
        this.authRepository = authRepository;
    }

    public boolean execute(Credentials credentials) {
        return authRepository.login(credentials);
    }
}