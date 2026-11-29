package com.kiran.walletlite.ui.login;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.kiran.walletlite.domain.model.Credentials;
import com.kiran.walletlite.domain.usecase.LoginUseCase;
import com.kiran.walletlite.ui.common.UiState;

import java.util.concurrent.ExecutorService;

public final class LoginViewModel extends ViewModel {
    private final LoginUseCase loginUseCase;
    private final ExecutorService executorService;
    private final MutableLiveData<UiState<Void>> uiState = new MutableLiveData<>();

    public LoginViewModel(LoginUseCase loginUseCase, ExecutorService executorService) {
        this.loginUseCase = loginUseCase;
        this.executorService = executorService;
        uiState.postValue(new UiState.Loading<>());
    }

    public LiveData<UiState<Void>> getUiState() {
        return uiState;
    }

    public void login(String email, String password) {
        uiState.postValue(new UiState.Loading<>());
        executorService.execute(() -> {
            Credentials credentials = new Credentials(email, password);
            boolean success = loginUseCase.execute(credentials);
            if (success) {
                uiState.postValue(new UiState.Success<>(null));
            } else {
                uiState.postValue(new UiState.Error<>(com.kiran.walletlite.R.string.login_error_invalid_credentials));
            }
        });
    }
}