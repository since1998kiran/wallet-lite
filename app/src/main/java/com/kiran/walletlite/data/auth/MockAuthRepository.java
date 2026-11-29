package com.kiran.walletlite.data.auth;

import com.kiran.walletlite.domain.model.Credentials;
import com.kiran.walletlite.domain.repository.AuthRepository;

public final class MockAuthRepository implements AuthRepository {
    private static final String DEMO_EMAIL = "demo@example.com";
    private static final String DEMO_PASSWORD = "password123";

    private boolean loggedIn = false;

    @Override
    public boolean login(Credentials credentials) {
        if (credentials == null) {
            return false;
        }
        if (DEMO_EMAIL.equals(credentials.getEmail()) && DEMO_PASSWORD.equals(credentials.getPassword())) {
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