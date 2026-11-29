package com.kiran.walletlite.ui.dashboard;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.kiran.walletlite.R;
import com.kiran.walletlite.domain.model.Account;
import com.kiran.walletlite.ui.common.MoneyFormatter;

import java.util.ArrayList;
import java.util.List;

public final class AccountAdapter extends RecyclerView.Adapter<AccountAdapter.AccountViewHolder> {
    private final List<Account> accounts = new ArrayList<>();
    private final OnAccountClickListener listener;
    private final Context context;

    public interface OnAccountClickListener {
        void onAccountClick(Account account);
    }

    public AccountAdapter(Context context, OnAccountClickListener listener) {
        this.context = context;
        this.listener = listener;
    }

    @NonNull
    @Override
    public AccountViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_account, parent, false);
        return new AccountViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AccountViewHolder holder, int position) {
        Account account = accounts.get(position);
        holder.bind(account);
    }

    @Override
    public int getItemCount() {
        return accounts.size();
    }

    public void setAccounts(List<Account> accounts) {
        this.accounts.clear();
        this.accounts.addAll(accounts);
        notifyDataSetChanged();
    }

    final class AccountViewHolder extends RecyclerView.ViewHolder {
        private final TextView nameTextView;
        private final TextView currencyTextView;
        private final TextView balanceTextView;

        public AccountViewHolder(@NonNull View itemView) {
            super(itemView);
            nameTextView = itemView.findViewById(R.id.accountNameTextView);
            currencyTextView = itemView.findViewById(R.id.accountCurrencyTextView);
            balanceTextView = itemView.findViewById(R.id.accountBalanceTextView);

            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && listener != null) {
                    listener.onAccountClick(accounts.get(position));
                }
            });
        }

        public void bind(Account account) {
            nameTextView.setText(account.getName());
            currencyTextView.setText(account.getCurrency().getCurrencyCode());
            balanceTextView.setText(MoneyFormatter.format(context, account.getBalance(), account.getCurrency()));
        }
    }
}