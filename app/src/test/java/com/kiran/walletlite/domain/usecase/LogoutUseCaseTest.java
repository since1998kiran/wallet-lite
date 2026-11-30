package com.kiran.walletlite.domain.usecase;

import com.kiran.walletlite.data.auth.FakeAuthRepository;
import com.kiran.walletlite.domain.model.Credentials;
import com.kiran.walletlite.testutil.TestCredentials;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class LogoutUseCaseTest {
    private FakeAuthRepository fakeAuthRepository;
    private LogoutUseCase logoutUseCase;

    @Before
    public void setUp() {
        fakeAuthRepository = new FakeAuthRepository();
        fakeAuthRepository.setShouldSucceed(true);
        fakeAuthRepository.login(new Credentials(TestCredentials.VALID_EMAIL, TestCredentials.VALID_PASSWORD));
        assertTrue(fakeAuthRepository.isLoggedIn());

        logoutUseCase = new LogoutUseCase(fakeAuthRepository);
    }

    @Test
    public void execute_logoutCallsRepositoryAndIsLoggedInBecomesFalse() {
        logoutUseCase.execute();

        assertFalse(fakeAuthRepository.isLoggedIn());
    }
}