package com.kiran.walletlite.data.auth;

import com.kiran.walletlite.domain.model.Credentials;
import com.kiran.walletlite.domain.repository.AuthRepository;

public final class FakeAuthRepository implements AuthRepository {
    private boolean shouldSucceed = true;
    private boolean shouldThrow = false;
    private boolean loggedIn = false;
    private Credentials lastCredentials;

    public void setShouldSucceed(boolean shouldSucceed) {
        this.shouldSucceed = shouldSucceed;
    }

    public void setShouldThrow(boolean shouldThrow) {
        this.shouldThrow = shouldThrow;
    }

    public Credentials getLastCredentials() {
        return lastCredentials;
    }

    @Override
    public boolean login(Credentials credentials) {
        lastCredentials = credentials;
        if (shouldThrow) {
            throw new RuntimeException("Repository error");
        }
        if (shouldSucceed) {
            loggedIn = true;
            return true;
        }
        return false;
    }

    @Override
    public void logout() {
        loggedIn = false;
    }

    @Override
    public boolean isLoggedIn() {
        return loggedIn;
    }
}