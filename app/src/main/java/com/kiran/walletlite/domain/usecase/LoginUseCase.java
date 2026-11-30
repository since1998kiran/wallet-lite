package com.kiran.walletlite.domain.usecase;

import com.kiran.walletlite.domain.repository.AuthRepository;

public final class LoginUseCase {
    private final AuthRepository authRepository;
    private static final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$";

    public LoginUseCase(AuthRepository authRepository) {
        this.authRepository = authRepository;
    }

    public LoginResult execute(String email, String password) {
        String trimmedEmail = email != null ? email.trim() : "";
        if (trimmedEmail.isEmpty()) {
            return LoginResult.failure(LoginError.EMPTY_EMAIL);
        }
        if (password == null || password.isEmpty()) {
            return LoginResult.failure(LoginError.EMPTY_PASSWORD);
        }
        if (!trimmedEmail.matches(EMAIL_REGEX)) {
            return LoginResult.failure(LoginError.INVALID_EMAIL_FORMAT);
        }

        try {
            boolean success = authRepository.login(new com.kiran.walletlite.domain.model.Credentials(trimmedEmail, password));
            if (!success) {
                return LoginResult.failure(LoginError.INVALID_CREDENTIALS);
            }
            return LoginResult.success();
        } catch (Exception e) {
            return LoginResult.failure(LoginError.UNKNOWN);
        }
    }
}