package com.kiran.walletlite.ui.statement;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.time.ZoneId;
import java.util.List;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.kiran.walletlite.R;
import com.kiran.walletlite.domain.model.Transaction;
import com.kiran.walletlite.domain.model.TransactionType;
import com.kiran.walletlite.ui.common.DateFormatter;
import com.kiran.walletlite.ui.common.MoneyFormatter;

public final class TransactionAdapter extends ListAdapter<Transaction, TransactionAdapter.TransactionViewHolder> {

    private final Context context;

    public TransactionAdapter(Context context) {
        super(diffCallback());
        this.context = context;
    }

    private static DiffUtil.ItemCallback<Transaction> diffCallback() {
        return new DiffUtil.ItemCallback<Transaction>() {
            @Override
            public boolean areItemsTheSame(@NonNull Transaction oldItem, @NonNull Transaction newItem) {
                return oldItem.getId().equals(newItem.getId());
            }

            @Override
            public boolean areContentsTheSame(@NonNull Transaction oldItem, @NonNull Transaction newItem) {
                return oldItem.equals(newItem);
            }
        };
    }

    @NonNull
    @Override
    public TransactionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_transaction, parent, false);
        return new TransactionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TransactionViewHolder holder, int position) {
        Transaction transaction = getItem(position);
        holder.bind(transaction);
    }

    public void setTransactions(List<Transaction> transactions) {
        submitList(transactions);
    }

    final class TransactionViewHolder extends RecyclerView.ViewHolder {
        private final TextView descriptionTextView;
        private final TextView dateTextView;
        private final TextView amountTextView;
        private final TextView balanceTextView;
        private final TextView typeTextView;

        public TransactionViewHolder(@NonNull View itemView) {
            super(itemView);
            descriptionTextView = itemView.findViewById(R.id.transactionDescriptionTextView);
            dateTextView = itemView.findViewById(R.id.transactionDateTextView);
            amountTextView = itemView.findViewById(R.id.transactionAmountTextView);
            balanceTextView = itemView.findViewById(R.id.transactionBalanceTextView);
            typeTextView = itemView.findViewById(R.id.transactionTypeTextView);
        }

        public void bind(Transaction transaction) {
            descriptionTextView.setText(transaction.getDescription());

            dateTextView.setText(DateFormatter.format(transaction.getTimestamp(), ZoneId.of("UTC")));

            String amountText = MoneyFormatter.formatSigned(transaction.getSignedAmount(), transaction.getCurrency());
            amountTextView.setText(amountText);
            amountTextView.setTextColor(context.getColor(
                    transaction.getType() == TransactionType.DEPOSIT ? R.color.transaction_deposit : R.color.transaction_payment));

            balanceTextView.setText(context.getString(R.string.statement_balance_after, MoneyFormatter.format(transaction.getBalanceAfter(), transaction.getCurrency())));

            typeTextView.setText(transaction.getType() == TransactionType.DEPOSIT ? R.string.transaction_type_deposit : R.string.transaction_type_payment);
            typeTextView.setBackgroundResource(transaction.getType() == TransactionType.DEPOSIT ? R.drawable.bg_transaction_type_deposit : R.drawable.bg_transaction_type_payment);
        }
    }
}