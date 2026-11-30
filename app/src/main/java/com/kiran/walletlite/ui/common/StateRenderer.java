package com.kiran.walletlite.ui.common;

import android.view.View;
import android.widget.TextView;

public final class StateRenderer {

    private StateRenderer() {}

    @FunctionalInterface
    public interface OnSuccess<T> {
        void onSuccess(UiState.Success<T> uiState);
    }

    public static <T> void render(UiState<T> uiState, View loadingView, View emptyView, View errorView, Runnable onRetry, OnSuccess<T> onSuccess) {
        if (uiState instanceof UiState.Loading) {
            loadingView.setVisibility(View.VISIBLE);
            emptyView.setVisibility(View.GONE);
            errorView.setVisibility(View.GONE);
        } else if (uiState instanceof UiState.Success) {
            loadingView.setVisibility(View.GONE);
            emptyView.setVisibility(View.GONE);
            errorView.setVisibility(View.GONE);
            onSuccess.onSuccess((UiState.Success<T>) uiState);
        } else if (uiState instanceof UiState.Empty) {
            loadingView.setVisibility(View.GONE);
            emptyView.setVisibility(View.VISIBLE);
        } else if (uiState instanceof UiState.Error) {
            loadingView.setVisibility(View.GONE);
            errorView.setVisibility(View.VISIBLE);
            ((TextView) errorView).setText(((UiState.Error<T>) uiState).getMessageResId());
            if (onRetry != null) {
                onRetry.run();
            }
        }
    }
}