package com.kiran.walletlite.ui.login;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.kiran.walletlite.R;
import com.kiran.walletlite.WalletApp;
import com.kiran.walletlite.di.AppContainer;
import com.kiran.walletlite.ui.common.UiState;
import com.kiran.walletlite.ui.dashboard.DashboardActivity;

public final class LoginActivity extends AppCompatActivity {
    private EditText emailEditText;
    private EditText passwordEditText;
    private Button loginButton;
    private ProgressBar progressBar;
    private TextView errorTextView;

    private LoginViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        emailEditText = findViewById(R.id.emailEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        loginButton = findViewById(R.id.loginButton);
        progressBar = findViewById(R.id.progressBar);
        errorTextView = findViewById(R.id.errorTextView);

        AppContainer container = ((WalletApp) getApplication()).getAppContainer();
        viewModel = new ViewModelProvider(this, new LoginViewModelFactory(container))
                .get(LoginViewModel.class);

        observeUiState();
        setupListeners();
    }

    private void observeUiState() {
        viewModel.getUiState().observe(this, uiState -> {
            if (uiState instanceof UiState.Loading) {
                showLoading(true);
                errorTextView.setVisibility(View.GONE);
            } else if (uiState instanceof UiState.Success) {
                showLoading(false);
                navigateToDashboard();
            } else if (uiState instanceof UiState.Error) {
                showLoading(false);
                errorTextView.setText(((UiState.Error<?>) uiState).getMessageResId());
                errorTextView.setVisibility(View.VISIBLE);
            }
        });
    }

    private void setupListeners() {
        loginButton.setOnClickListener(v -> attemptLogin());
    }

    private void attemptLogin() {
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString();

        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            errorTextView.setText(R.string.login_error_empty_fields);
            errorTextView.setVisibility(View.VISIBLE);
            return;
        }

        viewModel.login(email, password);
    }

    private void showLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        loginButton.setEnabled(!loading);
        emailEditText.setEnabled(!loading);
        passwordEditText.setEnabled(!loading);
    }

    private void navigateToDashboard() {
        Intent intent = new Intent(this, DashboardActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}