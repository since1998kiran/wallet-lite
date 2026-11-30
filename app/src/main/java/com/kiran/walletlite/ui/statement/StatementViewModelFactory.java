package com.kiran.walletlite.ui.statement;

import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.kiran.walletlite.di.AppContainer;
import com.kiran.walletlite.domain.usecase.GetAccountUseCase;
import com.kiran.walletlite.domain.usecase.GetStatementUseCase;

import java.util.concurrent.Executor;

public final class StatementViewModelFactory implements ViewModelProvider.Factory {
    private final AppContainer container;
    private final String accountId;

    public StatementViewModelFactory(AppContainer container, String accountId) {
        this.container = container;
        this.accountId = accountId;
    }

    @Override
    public <T extends ViewModel> T create(Class<T> modelClass) {
        if (modelClass.isAssignableFrom(StatementViewModel.class)) {
            GetAccountUseCase getAccountUseCase = container.getGetAccountUseCase();
            GetStatementUseCase getStatementUseCase = container.getGetStatementUseCase();
            Executor executor = container.getExecutorService();
            return modelClass.cast(new StatementViewModel(getAccountUseCase, getStatementUseCase, executor, accountId));
        }
        throw new IllegalArgumentException("Unknown ViewModel class: " + modelClass.getName());
    }
}