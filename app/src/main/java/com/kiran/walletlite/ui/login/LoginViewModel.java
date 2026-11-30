package com.kiran.walletlite.ui.login;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.kiran.walletlite.R;
import com.kiran.walletlite.domain.usecase.LoginError;
import com.kiran.walletlite.domain.usecase.LoginResult;
import com.kiran.walletlite.domain.usecase.LoginUseCase;
import com.kiran.walletlite.ui.common.Event;
import com.kiran.walletlite.ui.common.UiState;

import java.util.concurrent.ExecutorService;

public final class LoginViewModel extends ViewModel {
    private final LoginUseCase loginUseCase;
    private final ExecutorService executorService;
    private final MutableLiveData<UiState<Void>> uiState = new MutableLiveData<>();
    private final MutableLiveData<Event<Object>> navigationEvent = new MutableLiveData<>();
    private boolean isLoading = false;

    public LoginViewModel(LoginUseCase loginUseCase, ExecutorService executorService) {
        this.loginUseCase = loginUseCase;
        this.executorService = executorService;
    }

    public LiveData<UiState<Void>> getUiState() {
        return uiState;
    }

    public LiveData<Event<Object>> getNavigationEvent() {
        return navigationEvent;
    }

    public void login(String email, String password) {
        if (isLoading) {
            return;
        }
        isLoading = true;
        uiState.postValue(new UiState.Loading<>());
        executorService.execute(() -> {
            LoginResult result = loginUseCase.execute(email, password);
            isLoading = false;
            if (result.isSuccess()) {
                uiState.postValue(new UiState.Success<>(null));
                navigationEvent.postValue(new Event<>(new Object()));
            } else {
                int messageResId = mapErrorToStringRes(result.getError());
                uiState.postValue(new UiState.Error<>(messageResId));
            }
        });
    }

    private int mapErrorToStringRes(LoginError error) {
        switch (error) {
            case EMPTY_EMAIL:
                return R.string.login_error_empty_email;
            case EMPTY_PASSWORD:
                return R.string.login_error_empty_password;
            case INVALID_EMAIL_FORMAT:
                return R.string.login_error_invalid_email_format;
            case INVALID_CREDENTIALS:
                return R.string.login_error_invalid_credentials;
            case UNKNOWN:
            default:
                return R.string.login_error_unknown;
        }
    }
}