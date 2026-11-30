package com.kiran.walletlite.ui.dashboard;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.activity.OnBackPressedCallback;

import com.kiran.walletlite.R;
import com.kiran.walletlite.WalletApp;
import com.kiran.walletlite.di.AppContainer;
import com.kiran.walletlite.domain.model.Account;
import com.kiran.walletlite.ui.common.Event;
import com.kiran.walletlite.ui.common.LoginGuard;
import com.kiran.walletlite.ui.common.StateRenderer;
import com.kiran.walletlite.ui.common.UiState;
import com.kiran.walletlite.ui.login.LoginActivity;
import com.kiran.walletlite.ui.statement.StatementActivity;

import java.util.List;

public final class DashboardActivity extends AppCompatActivity implements AccountAdapter.OnAccountClickListener {
    private RecyclerView accountsRecyclerView;
    private ProgressBar progressBar;
    private TextView emptyTextView;

    private AccountAdapter adapter;
    private DashboardViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        AppContainer container = ((WalletApp) getApplication()).getAppContainer();
        LoginGuard.guard(container, this);

        setContentView(R.layout.activity_dashboard);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        setupOnBackPressedDispatcher();

        accountsRecyclerView = findViewById(R.id.accountsRecyclerView);
        progressBar = findViewById(R.id.progressBar);
        emptyTextView = findViewById(R.id.emptyTextView);

        adapter = new AccountAdapter(this);
        accountsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        accountsRecyclerView.setAdapter(adapter);

        viewModel = new ViewModelProvider(this, new DashboardViewModelFactory(container))
                .get(DashboardViewModel.class);

        observeUiState();
        observeLogoutEvent();
    }

    private void setupOnBackPressedDispatcher() {
        OnBackPressedCallback callback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                Intent intent = new Intent(DashboardActivity.this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
        };
        getOnBackPressedDispatcher().addCallback(this, callback);
    }

    private void observeUiState() {
        viewModel.getUiState().observe(this, uiState -> {
            StateRenderer.render(uiState, progressBar, emptyTextView, emptyTextView, () -> {}, uiState1 -> {
                List<Account> accounts = uiState1.getData();
                adapter.setAccounts(accounts);
            });
        });
    }

    private void observeLogoutEvent() {
        viewModel.getLogoutEvent().observe(this, event -> {
            if (event.getContentIfNotHandled() != null) {
                Intent intent = new Intent(this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
        });
    }

    private void showLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        accountsRecyclerView.setVisibility(loading ? View.GONE : View.VISIBLE);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_dashboard, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            viewModel.logout();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onAccountClick(Account account) {
        Intent intent = new Intent(this, StatementActivity.class);
        intent.putExtra(StatementActivity.EXTRA_ACCOUNT_ID, account.getId());
        startActivity(intent);
    }
}