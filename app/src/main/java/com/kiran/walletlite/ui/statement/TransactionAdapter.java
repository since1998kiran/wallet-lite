package com.kiran.walletlite.ui.statement;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.kiran.walletlite.R;
import com.kiran.walletlite.domain.model.Transaction;
import com.kiran.walletlite.domain.model.TransactionType;
import com.kiran.walletlite.ui.common.DateFormatter;
import com.kiran.walletlite.ui.common.MoneyFormatter;

import java.util.ArrayList;
import java.util.List;

public final class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder> {
    private final List<Transaction> transactions = new ArrayList<>();
    private final Context context;

    public TransactionAdapter(Context context) {
        this.context = context;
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
        Transaction transaction = transactions.get(position);
        holder.bind(transaction);
    }

    @Override
    public int getItemCount() {
        return transactions.size();
    }

    public void setTransactions(List<Transaction> transactions) {
        this.transactions.clear();
        this.transactions.addAll(transactions);
        notifyDataSetChanged();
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
            dateTextView.setText(DateFormatter.format(context, transaction.getTimestamp()));

            boolean isDeposit = transaction.getType() == TransactionType.DEPOSIT;
            String amountPrefix = isDeposit ? "+" : "-";
            String amountText = amountPrefix + MoneyFormatter.formatPlain(transaction.getAmount(), transaction.getCurrency());
            amountTextView.setText(amountText);
            amountTextView.setTextColor(context.getColor(isDeposit ? R.color.transaction_deposit : R.color.transaction_payment));

            balanceTextView.setText(context.getString(R.string.statement_balance_after, MoneyFormatter.formatPlain(transaction.getBalanceAfter(), transaction.getCurrency())));

            typeTextView.setText(isDeposit ? R.string.transaction_type_deposit : R.string.transaction_type_payment);
            typeTextView.setBackgroundResource(isDeposit ? R.drawable.bg_transaction_type_deposit : R.drawable.bg_transaction_type_payment);
        }
    }
}