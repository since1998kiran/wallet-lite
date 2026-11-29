package com.kiran.walletlite.ui.common;

public sealed interface UiState<T> permits UiState.Loading, UiState.Success, UiState.Empty, UiState.Error {
    final class Loading<T> implements UiState<T> {
        public Loading() {}
    }

    final class Success<T> implements UiState<T> {
        private final T data;

        public Success(T data) {
            this.data = data;
        }

        public T getData() {
            return data;
        }
    }

    final class Empty<T> implements UiState<T> {
        private final int messageResId;

        public Empty(int messageResId) {
            this.messageResId = messageResId;
        }

        public int getMessageResId() {
            return messageResId;
        }
    }

    final class Error<T> implements UiState<T> {
        private final int messageResId;

        public Error(int messageResId) {
            this.messageResId = messageResId;
        }

        public int getMessageResId() {
            return messageResId;
        }
    }
}