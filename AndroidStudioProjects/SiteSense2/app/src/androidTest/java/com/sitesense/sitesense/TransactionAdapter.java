package com.sitesense.sitesense;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class TransactionAdapter extends
        RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder> {

    public interface TransactionActionListener {
        void onEditTransaction(Transaction transaction);
        void onDeleteTransaction(Transaction transaction);
    }

    private final List<Transaction> transactionList;
    private final TransactionActionListener listener;

    public TransactionAdapter(List<Transaction> transactionList,
                              TransactionActionListener listener) {
        this.transactionList = transactionList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public TransactionViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_transaction, parent, false);
        return new TransactionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TransactionViewHolder holder,
                                 int position) {
        Transaction t = transactionList.get(position);

        holder.tvCategoryEmoji.setText(t.getCategoryEmoji());
        holder.tvTransactionTitle.setText(t.getTitle());
        holder.tvCategory.setText(t.getCategory());
        holder.tvTimeAgo.setText(t.getTimeAgo());
        holder.tvAmount.setText(t.getFormattedAmount());
        holder.tvAmount.setTextColor(t.getAmountColor());

        holder.btnEditTransaction.setOnClickListener(v -> {
            if (listener != null) listener.onEditTransaction(t);
        });
        holder.btnDeleteTransaction.setOnClickListener(v -> {
            if (listener != null) listener.onDeleteTransaction(t);
        });
    }

    @Override
    public int getItemCount() { return transactionList.size(); }

    public void updateList(List<Transaction> newList) {
        transactionList.clear();
        transactionList.addAll(newList);
        notifyDataSetChanged();
    }

    public void remove(Transaction t) {
        int pos = transactionList.indexOf(t);
        if (pos != -1) {
            transactionList.remove(pos);
            notifyItemRemoved(pos);
        }
    }

    public static class TransactionViewHolder extends RecyclerView.ViewHolder {
        TextView tvCategoryEmoji, tvTransactionTitle;
        TextView tvCategory, tvTimeAgo, tvAmount;
        ImageButton btnEditTransaction, btnDeleteTransaction;

        public TransactionViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategoryEmoji = itemView.findViewById(R.id.tvCategoryEmoji);
            tvTransactionTitle = itemView.findViewById(R.id.tvTransactionTitle);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvTimeAgo = itemView.findViewById(R.id.tvTimeAgo);
            tvAmount = itemView.findViewById(R.id.tvAmount);
            btnEditTransaction = itemView.findViewById(R.id.btnEditTransaction);
            btnDeleteTransaction = itemView.findViewById(R.id.btnDeleteTransaction);
        }
    }
}