package com.kiran.walletlite.ui.login;

import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.kiran.walletlite.di.AppContainer;
import com.kiran.walletlite.domain.usecase.LoginUseCase;

import java.util.concurrent.ExecutorService;

public final class LoginViewModelFactory implements ViewModelProvider.Factory {
    private final AppContainer container;

    public LoginViewModelFactory(AppContainer container) {
        this.container = container;
    }

    @Override
    public <T extends ViewModel> T create(Class<T> modelClass) {
        if (modelClass.isAssignableFrom(LoginViewModel.class)) {
            LoginUseCase loginUseCase = container.getLoginUseCase();
            ExecutorService executorService = container.getExecutorService();
            return modelClass.cast(new LoginViewModel(loginUseCase, executorService));
        }
        throw new IllegalArgumentException("Unknown ViewModel class: " + modelClass.getName());
    }
}