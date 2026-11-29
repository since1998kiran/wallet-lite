package com.kiran.walletlite.ui.statement;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.kiran.walletlite.domain.model.Transaction;
import com.kiran.walletlite.domain.usecase.GetStatementUseCase;
import com.kiran.walletlite.ui.common.UiState;

import java.util.List;
import java.util.concurrent.ExecutorService;

public final class StatementViewModel extends ViewModel {
    private final GetStatementUseCase getStatementUseCase;
    private final ExecutorService executorService;
    private final MutableLiveData<UiState<List<Transaction>>> uiState = new MutableLiveData<>();
    private String accountId;

    public StatementViewModel(GetStatementUseCase getStatementUseCase, ExecutorService executorService) {
        this.getStatementUseCase = getStatementUseCase;
        this.executorService = executorService;
    }

    public LiveData<UiState<List<Transaction>>> getUiState() {
        return uiState;
    }

    public void setAccountId(String accountId) {
        this.accountId = accountId;
        loadStatement();
    }

    private void loadStatement() {
        if (accountId == null) {
            return;
        }
        uiState.postValue(new UiState.Loading<>());
        executorService.execute(() -> {
            List<Transaction> transactions = getStatementUseCase.execute(accountId);
            if (transactions.isEmpty()) {
                uiState.postValue(new UiState.Empty<>(com.kiran.walletlite.R.string.statement_empty));
            } else {
                uiState.postValue(new UiState.Success<>(transactions));
            }
        });
    }
}