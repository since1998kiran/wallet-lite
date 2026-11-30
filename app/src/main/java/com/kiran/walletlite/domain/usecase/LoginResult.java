package com.kiran.walletlite.domain.usecase;

public final class LoginResult {
    private final boolean success;
    private final LoginError error;

    private LoginResult(boolean success, LoginError error) {
        this.success = success;
        this.error = error;
    }

    public static LoginResult success() {
        return new LoginResult(true, null);
    }

    public static LoginResult failure(LoginError error) {
        return new LoginResult(false, error);
    }

    public boolean isSuccess() {
        return success;
    }

    public LoginError getError() {
        return error;
    }
}