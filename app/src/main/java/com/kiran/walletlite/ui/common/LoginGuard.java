package com.kiran.walletlite.ui.common;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.kiran.walletlite.di.AppContainer;
import com.kiran.walletlite.ui.login.LoginActivity;

public final class LoginGuard {

    private LoginGuard() {}

    public static void guard(AppContainer container, AppCompatActivity activity) {
        if (!container.getAuthRepository().isLoggedIn()) {
            Intent intent = new Intent(activity, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            activity.startActivity(intent);
            activity.finish();
        }
    }
}