package com.kiran.walletlite.data.auth;

import com.kiran.walletlite.domain.model.Credentials;
import com.kiran.walletlite.testutil.TestCredentials;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class MockAuthRepositoryTest {
    private MockAuthRepository mockAuthRepository;

    @Before
    public void setUp() {
        mockAuthRepository = new MockAuthRepository(0);
    }

    @Test
    public void login_correctCredentials_returnsTrueAndIsLoggedIn() {
        Credentials credentials = new Credentials(TestCredentials.VALID_EMAIL, TestCredentials.VALID_PASSWORD);

        boolean result = mockAuthRepository.login(credentials);

        assertTrue(result);
        assertTrue(mockAuthRepository.isLoggedIn());
    }

    @Test
    public void login_wrongPassword_returnsFalse() {
        Credentials credentials = new Credentials(TestCredentials.VALID_EMAIL, TestCredentials.WRONG_PASSWORD);

        boolean result = mockAuthRepository.login(credentials);

        assertFalse(result);
        assertFalse(mockAuthRepository.isLoggedIn());
    }

    @Test
    public void login_unknownEmail_returnsFalse() {
        Credentials credentials = new Credentials(TestCredentials.UNKNOWN_EMAIL, TestCredentials.VALID_PASSWORD);

        boolean result = mockAuthRepository.login(credentials);

        assertFalse(result);
        assertFalse(mockAuthRepository.isLoggedIn());
    }

    @Test
    public void logout_clearsSession() {
        Credentials credentials = new Credentials(TestCredentials.VALID_EMAIL, TestCredentials.VALID_PASSWORD);
        mockAuthRepository.login(credentials);
        assertTrue(mockAuthRepository.isLoggedIn());

        mockAuthRepository.logout();

        assertFalse(mockAuthRepository.isLoggedIn());
    }
}