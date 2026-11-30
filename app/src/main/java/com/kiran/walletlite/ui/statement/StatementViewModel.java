package com.kiran.walletlite.ui.statement;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.kiran.walletlite.domain.model.Transaction;
import com.kiran.walletlite.domain.usecase.GetAccountUseCase;
import com.kiran.walletlite.domain.usecase.GetStatementUseCase;
import com.kiran.walletlite.ui.common.MoneyFormatter;
import com.kiran.walletlite.ui.common.UiState;

import java.util.List;
import java.util.concurrent.Executor;

public final class StatementViewModel extends ViewModel {
    private final GetAccountUseCase getAccountUseCase;
    private final GetStatementUseCase getStatementUseCase;
    private final Executor executor;
    private final MutableLiveData<UiState<StatementResult>> uiState = new MutableLiveData<>();
    private final String accountId;

    public StatementViewModel(GetAccountUseCase getAccountUseCase, GetStatementUseCase getStatementUseCase,
                              Executor executor, String accountId) {
        this.getAccountUseCase = getAccountUseCase;
        this.getStatementUseCase = getStatementUseCase;
        this.executor = executor;
        this.accountId = accountId;
        load();
    }

    public LiveData<UiState<StatementResult>> getUiState() {
        return uiState;
    }

    public void retry() {
        load();
    }

    private void load() {
        uiState.postValue(new UiState.Loading<>());
        executor.execute(() -> {
            try {
                com.kiran.walletlite.domain.model.Account account = getAccountUseCase.execute(accountId);
                List<Transaction> transactions = getStatementUseCase.execute(accountId);
                String formattedBalance = MoneyFormatter.format(account.getBalance(), account.getCurrency());
                StatementResult result = new StatementResult(account.getName(), formattedBalance, transactions);
                if (transactions.isEmpty()) {
                    uiState.postValue(new UiState.Empty<>(com.kiran.walletlite.R.string.statement_empty));
                } else {
                    uiState.postValue(new UiState.Success<>(result));
                }
            } catch (com.kiran.walletlite.domain.usecase.AccountNotFoundException e) {
                uiState.postValue(new UiState.Error<>(com.kiran.walletlite.R.string.statement_error_unknown_account));
            } catch (Exception e) {
                uiState.postValue(new UiState.Error<>(com.kiran.walletlite.R.string.statement_error_unknown_fallback));
            }
        });
    }
}