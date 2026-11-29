package com.kiran.walletlite.domain.repository;

import com.kiran.walletlite.domain.model.Credentials;

public interface AuthRepository {
    boolean login(Credentials credentials);
    void logout();
    boolean isLoggedIn();
}