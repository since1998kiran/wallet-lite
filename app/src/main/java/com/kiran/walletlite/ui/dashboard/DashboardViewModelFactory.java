package com.kiran.walletlite.ui.dashboard;

import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.kiran.walletlite.di.AppContainer;
import com.kiran.walletlite.domain.usecase.GetAccountsUseCase;
import com.kiran.walletlite.domain.usecase.LogoutUseCase;

import java.util.concurrent.ExecutorService;

public final class DashboardViewModelFactory implements ViewModelProvider.Factory {
    private final AppContainer container;

    public DashboardViewModelFactory(AppContainer container) {
        this.container = container;
    }

    @Override
    public <T extends ViewModel> T create(Class<T> modelClass) {
        if (modelClass.isAssignableFrom(DashboardViewModel.class)) {
            GetAccountsUseCase getAccountsUseCase = container.getGetAccountsUseCase();
            LogoutUseCase logoutUseCase = container.getLogoutUseCase();
            ExecutorService executorService = container.getExecutorService();
            return modelClass.cast(new DashboardViewModel(getAccountsUseCase, logoutUseCase, executorService));
        }
        throw new IllegalArgumentException("Unknown ViewModel class: " + modelClass.getName());
    }
}