package com.fintech.nova;

import android.graphics.Color;
import android.text.format.DateFormat;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.Date;
import java.util.List;

public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.ViewHolder> {

    private final List<Transaction> transactionList;

    public TransactionAdapter(List<Transaction> transactionList) {
        this.transactionList = transactionList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_transaction, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Transaction transaction = transactionList.get(position);

        holder.tvTransactionTitle.setText(transaction.getTitle());
        holder.tvTransactionAmount.setText(transaction.getFormattedAmount());

        // Date logic using Firebase toDate()
        if (transaction.getTimestamp() != null) {
            Date date = transaction.getTimestamp().toDate();
            String formattedDate = DateFormat.format("dd MMM yyyy • hh:mm a", date).toString();
            holder.tvTransactionDate.setText(formattedDate);
        } else {
            holder.tvTransactionDate.setText("Pending...");
        }

        // Icon set karna (Fall back icon agar 0 ho)
        if (transaction.getIcon() != 0) {
            holder.ivTransactionIcon.setImageResource(transaction.getIcon());
        } else {
            holder.ivTransactionIcon.setImageResource(R.drawable.ic_transaction_default);
        }

        // Color Logic using helper method from Transaction class
        if (transaction.isDebit()) {
            holder.tvTransactionAmount.setTextColor(Color.parseColor("#FF5252")); // Debit: Red
        } else {
            holder.tvTransactionAmount.setTextColor(Color.parseColor("#00E676")); // Credit: Green
        }
    }

    @Override
    public int getItemCount() {
        return transactionList != null ? transactionList.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTransactionTitle, tvTransactionAmount, tvTransactionDate;
        ImageView ivTransactionIcon;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTransactionTitle = itemView.findViewById(R.id.tvTransactionTitle);
            tvTransactionAmount = itemView.findViewById(R.id.tvTransactionAmount);
            tvTransactionDate = itemView.findViewById(R.id.tvTransactionDate);
            ivTransactionIcon = itemView.findViewById(R.id.ivTransactionIcon);
        }
    }
}