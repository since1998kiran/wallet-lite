package com.kiran.walletlite.ui.dashboard;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.util.List;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.kiran.walletlite.R;
import com.kiran.walletlite.domain.model.Account;
import com.kiran.walletlite.ui.common.MoneyFormatter;

public final class AccountAdapter extends ListAdapter<Account, AccountAdapter.AccountViewHolder> {

    private final OnAccountClickListener listener;

    public AccountAdapter(OnAccountClickListener listener) {
        super(diffCallback());
        this.listener = listener;
    }

    private static DiffUtil.ItemCallback<Account> diffCallback() {
        return new DiffUtil.ItemCallback<Account>() {
            @Override
            public boolean areItemsTheSame(@NonNull Account oldItem, @NonNull Account newItem) {
                return oldItem.getId().equals(newItem.getId());
            }

            @Override
            public boolean areContentsTheSame(@NonNull Account oldItem, @NonNull Account newItem) {
                return oldItem.equals(newItem);
            }
        };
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
        Account account = getItem(position);
        holder.bind(account);
    }

    public void setAccounts(List<Account> accounts) {
        submitList(accounts);
    }

    public interface OnAccountClickListener {
        void onAccountClick(Account account);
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
                    listener.onAccountClick(getItem(position));
                }
            });
        }

        public void bind(Account account) {
            nameTextView.setText(account.getName());
            currencyTextView.setText(account.getCurrency().getCurrencyCode());
            balanceTextView.setText(MoneyFormatter.format(account.getBalance(), account.getCurrency()));
        }
    }
}