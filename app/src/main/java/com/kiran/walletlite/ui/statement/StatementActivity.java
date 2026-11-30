package com.kiran.walletlite.ui.statement;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.kiran.walletlite.R;
import com.kiran.walletlite.WalletApp;
import com.kiran.walletlite.di.AppContainer;
import com.kiran.walletlite.domain.model.Transaction;
import com.kiran.walletlite.ui.common.Event;
import com.kiran.walletlite.ui.common.UiState;
import com.kiran.walletlite.ui.login.LoginActivity;

import java.util.List;

public final class StatementActivity extends AppCompatActivity {
    public static final String EXTRA_ACCOUNT_ID = "extra_account_id";

    private RecyclerView transactionsRecyclerView;
    private ProgressBar progressBar;
    private TextView emptyTextView;
    private TextView accountNameTextView;
    private TextView accountBalanceTextView;

    private TransactionAdapter adapter;
    private StatementViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        AppContainer container = ((WalletApp) getApplication()).getAppContainer();
        if (!container.getAuthRepository().isLoggedIn()) {
            redirectToLogin();
            return;
        }

        setContentView(R.layout.activity_statement);

        transactionsRecyclerView = findViewById(R.id.transactionsRecyclerView);
        progressBar = findViewById(R.id.progressBar);
        emptyTextView = findViewById(R.id.emptyTextView);
        accountNameTextView = findViewById(R.id.accountNameTextView);
        accountBalanceTextView = findViewById(R.id.accountBalanceTextView);

        String accountId = getIntent().getStringExtra(EXTRA_ACCOUNT_ID);

        adapter = new TransactionAdapter(this);
        transactionsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        transactionsRecyclerView.setAdapter(adapter);

        viewModel = new ViewModelProvider(this, new StatementViewModelFactory(container, accountId))
                .get(StatementViewModel.class);

        observeUiState();
    }

    private void observeUiState() {
        viewModel.getUiState().observe(this, uiState -> {
            if (uiState instanceof UiState.Loading) {
                showLoading(true);
            } else if (uiState instanceof UiState.Success) {
                showLoading(false);
                StatementResult result = (StatementResult) ((UiState.Success<?>) uiState).getData();
                accountNameTextView.setText(result.getAccountName());
                accountBalanceTextView.setText(getString(R.string.statement_balance, result.getFormattedBalance()));
                adapter.setTransactions(result.getTransactions());
                emptyTextView.setVisibility(View.GONE);
            } else if (uiState instanceof UiState.Empty) {
                showLoading(false);
                emptyTextView.setText(((UiState.Empty<?>) uiState).getMessageResId());
                emptyTextView.setVisibility(View.VISIBLE);
            } else if (uiState instanceof UiState.Error) {
                showLoading(false);
                emptyTextView.setText(((UiState.Error<?>) uiState).getMessageResId());
                emptyTextView.setVisibility(View.VISIBLE);
            }
        });
    }

    private void showLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        transactionsRecyclerView.setVisibility(loading ? View.GONE : View.VISIBLE);
        accountNameTextView.setVisibility(loading ? View.GONE : View.VISIBLE);
        accountBalanceTextView.setVisibility(loading ? View.GONE : View.VISIBLE);
    }

    private void redirectToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}