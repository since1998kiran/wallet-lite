package com.kiran.walletlite.ui.statement;

import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.kiran.walletlite.di.AppContainer;
import com.kiran.walletlite.domain.usecase.GetStatementUseCase;

import java.util.concurrent.ExecutorService;

public final class StatementViewModelFactory implements ViewModelProvider.Factory {
    private final AppContainer container;

    public StatementViewModelFactory(AppContainer container) {
        this.container = container;
    }

    @Override
    public <T extends ViewModel> T create(Class<T> modelClass) {
        if (modelClass.isAssignableFrom(StatementViewModel.class)) {
            GetStatementUseCase getStatementUseCase = container.getGetStatementUseCase();
            ExecutorService executorService = container.getExecutorService();
            return modelClass.cast(new StatementViewModel(getStatementUseCase, executorService));
        }
        throw new IllegalArgumentException("Unknown ViewModel class: " + modelClass.getName());
    }
}