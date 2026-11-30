package com.kiran.walletlite.domain.usecase;

import com.kiran.walletlite.data.auth.FakeAuthRepository;
import com.kiran.walletlite.testutil.TestCredentials;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class LoginUseCaseTest {
    private FakeAuthRepository fakeAuthRepository;
    private LoginUseCase loginUseCase;

    @Before
    public void setUp() {
        fakeAuthRepository = new FakeAuthRepository();
        loginUseCase = new LoginUseCase(fakeAuthRepository);
    }

    @Test
    public void execute_validCredentials_returnsSuccess() {
        fakeAuthRepository.setShouldSucceed(true);

        LoginResult result = loginUseCase.execute(TestCredentials.VALID_EMAIL, TestCredentials.VALID_PASSWORD);

        assertTrue(result.isSuccess());
        assertNull(result.getError());
    }

    @Test
    public void execute_wrongPassword_returnsInvalidCredentials() {
        fakeAuthRepository.setShouldSucceed(false);

        LoginResult result = loginUseCase.execute(TestCredentials.VALID_EMAIL, TestCredentials.WRONG_PASSWORD);

        assertFalse(result.isSuccess());
        assertEquals(LoginError.INVALID_CREDENTIALS, result.getError());
    }

    @Test
    public void execute_unknownEmail_returnsInvalidCredentials() {
        fakeAuthRepository.setShouldSucceed(false);

        LoginResult result = loginUseCase.execute(TestCredentials.UNKNOWN_EMAIL, TestCredentials.VALID_PASSWORD);

        assertFalse(result.isSuccess());
        assertEquals(LoginError.INVALID_CREDENTIALS, result.getError());
    }

    @Test
    public void execute_emptyEmail_returnsEmptyEmailError() {
        LoginResult result = loginUseCase.execute("", TestCredentials.VALID_PASSWORD);

        assertFalse(result.isSuccess());
        assertEquals(LoginError.EMPTY_EMAIL, result.getError());
        assertNull(fakeAuthRepository.getLastCredentials());
    }

    @Test
    public void execute_whitespaceOnlyEmail_returnsEmptyEmailError() {
        LoginResult result = loginUseCase.execute("   ", TestCredentials.VALID_PASSWORD);

        assertFalse(result.isSuccess());
        assertEquals(LoginError.EMPTY_EMAIL, result.getError());
        assertNull(fakeAuthRepository.getLastCredentials());
    }

    @Test
    public void execute_emptyPassword_returnsEmptyPasswordError() {
        LoginResult result = loginUseCase.execute(TestCredentials.VALID_EMAIL, "");

        assertFalse(result.isSuccess());
        assertEquals(LoginError.EMPTY_PASSWORD, result.getError());
        assertNull(fakeAuthRepository.getLastCredentials());
    }

    @Test
    public void execute_malformedEmail_returnsInvalidEmailFormatError() {
        LoginResult result = loginUseCase.execute("not-an-email", TestCredentials.VALID_PASSWORD);

        assertFalse(result.isSuccess());
        assertEquals(LoginError.INVALID_EMAIL_FORMAT, result.getError());
        assertNull(fakeAuthRepository.getLastCredentials());
    }

    @Test
    public void execute_repositoryThrows_returnsUnknownError() {
        fakeAuthRepository.setShouldThrow(true);

        LoginResult result = loginUseCase.execute(TestCredentials.VALID_EMAIL, TestCredentials.VALID_PASSWORD);

        assertFalse(result.isSuccess());
        assertEquals(LoginError.UNKNOWN, result.getError());
    }

    @Test
    public void execute_validationFails_repositoryNotCalled() {
        fakeAuthRepository.setShouldSucceed(true);

        loginUseCase.execute("", TestCredentials.VALID_PASSWORD);

        assertNull(fakeAuthRepository.getLastCredentials());
    }

    @Test
    public void execute_validCredentials_repositoryReportsLoggedIn() {
        fakeAuthRepository.setShouldSucceed(true);

        loginUseCase.execute(TestCredentials.VALID_EMAIL, TestCredentials.VALID_PASSWORD);

        assertTrue(fakeAuthRepository.isLoggedIn());
    }
}