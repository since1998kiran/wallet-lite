package com.kiran.walletlite.di;

import com.kiran.walletlite.data.auth.MockAuthRepository;
import com.kiran.walletlite.data.wallet.InMemoryWalletDataSource;
import com.kiran.walletlite.data.wallet.WalletDataSource;
import com.kiran.walletlite.data.wallet.WalletRepositoryImpl;
import com.kiran.walletlite.domain.repository.AuthRepository;
import com.kiran.walletlite.domain.repository.WalletRepository;
import com.kiran.walletlite.domain.usecase.GetAccountUseCase;
import com.kiran.walletlite.domain.usecase.GetAccountsUseCase;
import com.kiran.walletlite.domain.usecase.GetStatementUseCase;
import com.kiran.walletlite.domain.usecase.LoginUseCase;
import com.kiran.walletlite.domain.usecase.LogoutUseCase;

import java.time.Clock;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class AppContainer {
    private final AuthRepository authRepository;
    private final WalletRepository walletRepository;
    private final LoginUseCase loginUseCase;
    private final LogoutUseCase logoutUseCase;
    private final GetAccountsUseCase getAccountsUseCase;
    private final GetAccountUseCase getAccountUseCase;
    private final GetStatementUseCase getStatementUseCase;
    private final ExecutorService executorService;
    private final Clock clock;

    public AppContainer() {
        this.clock = Clock.systemUTC();
        this.executorService = Executors.newSingleThreadExecutor();
        this.authRepository = new MockAuthRepository();
        WalletDataSource walletDataSource = new InMemoryWalletDataSource(clock);
        this.walletRepository = new WalletRepositoryImpl(walletDataSource);

        this.loginUseCase = new LoginUseCase(authRepository);
        this.logoutUseCase = new LogoutUseCase(authRepository);
        this.getAccountsUseCase = new GetAccountsUseCase(walletRepository);
        this.getAccountUseCase = new GetAccountUseCase(walletRepository);
        this.getStatementUseCase = new GetStatementUseCase(walletRepository, clock);
    }

    public AuthRepository getAuthRepository() {
        return authRepository;
    }

    public WalletRepository getWalletRepository() {
        return walletRepository;
    }

    public LoginUseCase getLoginUseCase() {
        return loginUseCase;
    }

    public LogoutUseCase getLogoutUseCase() {
        return logoutUseCase;
    }

    public GetAccountsUseCase getGetAccountsUseCase() {
        return getAccountsUseCase;
    }

    public GetAccountUseCase getGetAccountUseCase() {
        return getAccountUseCase;
    }

    public GetStatementUseCase getGetStatementUseCase() {
        return getStatementUseCase;
    }

    public ExecutorService getExecutorService() {
        return executorService;
    }

    public Clock getClock() {
        return clock;
    }

    public void shutdown() {
        executorService.shutdown();
    }
}