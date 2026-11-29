package com.kiran.walletlite;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.kiran.walletlite.di.AppContainer;
import com.kiran.walletlite.ui.dashboard.DashboardActivity;
import com.kiran.walletlite.ui.login.LoginActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        AppContainer container = ((WalletApp) getApplication()).getAppContainer();
        boolean loggedIn = container.getAuthRepository().isLoggedIn();

        Intent intent;
        if (loggedIn) {
            intent = new Intent(this, DashboardActivity.class);
        } else {
            intent = new Intent(this, LoginActivity.class);
        }
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}