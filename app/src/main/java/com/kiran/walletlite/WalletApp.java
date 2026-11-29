package com.kiran.walletlite;

import android.app.Application;

import com.kiran.walletlite.di.AppContainer;

public final class WalletApp extends Application {
    private AppContainer appContainer;

    @Override
    public void onCreate() {
        super.onCreate();
        appContainer = new AppContainer();
    }

    public AppContainer getAppContainer() {
        return appContainer;
    }
}