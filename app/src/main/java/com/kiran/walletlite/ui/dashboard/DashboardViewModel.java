package com.kiran.walletlite.ui.dashboard;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.kiran.walletlite.domain.model.Account;
import com.kiran.walletlite.domain.usecase.GetAccountsUseCase;
import com.kiran.walletlite.domain.usecase.LogoutUseCase;
import com.kiran.walletlite.ui.common.Event;
import com.kiran.walletlite.ui.common.UiState;

import java.util.List;
import java.util.concurrent.ExecutorService;

public final class DashboardViewModel extends ViewModel {
    private final GetAccountsUseCase getAccountsUseCase;
    private final LogoutUseCase logoutUseCase;
    private final ExecutorService executorService;
    private final MutableLiveData<UiState<List<Account>>> uiState = new MutableLiveData<>();
    private final MutableLiveData<Event<Object>> logoutEvent = new MutableLiveData<>();

    public DashboardViewModel(GetAccountsUseCase getAccountsUseCase, LogoutUseCase logoutUseCase,
                              ExecutorService executorService) {
        this.getAccountsUseCase = getAccountsUseCase;
        this.logoutUseCase = logoutUseCase;
        this.executorService = executorService;
        loadAccounts();
    }

    public LiveData<UiState<List<Account>>> getUiState() {
        return uiState;
    }

    public LiveData<Event<Object>> getLogoutEvent() {
        return logoutEvent;
    }

    private void loadAccounts() {
        uiState.postValue(new UiState.Loading<>());
        executorService.execute(() -> {
            List<Account> accounts = getAccountsUseCase.execute();
            if (accounts.isEmpty()) {
                uiState.postValue(new UiState.Empty<>(com.kiran.walletlite.R.string.dashboard_empty_accounts));
            } else {
                uiState.postValue(new UiState.Success<>(accounts));
            }
        });
    }

    public void logout() {
        executorService.execute(() -> {
            logoutUseCase.execute();
            logoutEvent.postValue(new Event<>(new Object()));
        });
    }
}