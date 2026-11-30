package com.kiran.walletlite.data.auth;

import com.kiran.walletlite.domain.model.Credentials;
import com.kiran.walletlite.domain.repository.AuthRepository;

public final class MockAuthRepository implements AuthRepository {
    private static final String DEMO_EMAIL = "demo@example.com";
    private static final String DEMO_PASSWORD = "password123";
    private static final int DEFAULT_LATENCY_MILLIS = 800;

    private final int latencyMillis;
    private boolean loggedIn = false;

    public MockAuthRepository() {
        this(DEFAULT_LATENCY_MILLIS);
    }

    public MockAuthRepository(int latencyMillis) {
        this.latencyMillis = latencyMillis;
    }

    @Override
    public boolean login(Credentials credentials) {
        if (credentials == null) {
            return false;
        }
        if (latencyMillis > 0) {
            try {
                Thread.sleep(latencyMillis);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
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