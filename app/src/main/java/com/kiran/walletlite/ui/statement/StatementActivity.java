package com.kiran.walletlite.ui.statement;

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
import com.kiran.walletlite.ui.common.UiState;

import java.util.List;

public final class StatementActivity extends AppCompatActivity {
    public static final String EXTRA_ACCOUNT_ID = "extra_account_id";
    public static final String EXTRA_ACCOUNT_NAME = "extra_account_name";

    private RecyclerView transactionsRecyclerView;
    private ProgressBar progressBar;
    private TextView emptyTextView;
    private TextView accountNameTextView;

    private TransactionAdapter adapter;
    private StatementViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statement);

        transactionsRecyclerView = findViewById(R.id.transactionsRecyclerView);
        progressBar = findViewById(R.id.progressBar);
        emptyTextView = findViewById(R.id.emptyTextView);
        accountNameTextView = findViewById(R.id.accountNameTextView);

        String accountId = getIntent().getStringExtra(EXTRA_ACCOUNT_ID);
        String accountName = getIntent().getStringExtra(EXTRA_ACCOUNT_NAME);

        if (accountName != null) {
            accountNameTextView.setText(accountName);
        }

        adapter = new TransactionAdapter(this);
        transactionsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        transactionsRecyclerView.setAdapter(adapter);

        AppContainer container = ((WalletApp) getApplication()).getAppContainer();
        viewModel = new ViewModelProvider(this, new StatementViewModelFactory(container))
                .get(StatementViewModel.class);

        viewModel.setAccountId(accountId);
        observeUiState();
    }

    private void observeUiState() {
        viewModel.getUiState().observe(this, uiState -> {
            if (uiState instanceof UiState.Loading) {
                showLoading(true);
            } else if (uiState instanceof UiState.Success) {
                showLoading(false);
                List<Transaction> transactions = ((UiState.Success<List<Transaction>>) uiState).getData();
                adapter.setTransactions(transactions);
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
    }
}