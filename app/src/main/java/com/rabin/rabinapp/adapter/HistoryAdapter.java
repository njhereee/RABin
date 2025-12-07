package com.rabin.rabinapp.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.rabin.rabinapp.R;
import com.rabin.rabinapp.database.entity.History;
import com.rabin.rabinapp.utils.CurrencyFormatter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {
    private List<History> historyList;
    private OnViewClickListener listener;

    public interface OnViewClickListener {
        void onViewClick(History history);
    }

    public HistoryAdapter(List<History> historyList, OnViewClickListener listener) {
        this.historyList = historyList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        History history = historyList.get(position);
        holder.titleText.setText(history.getTitle());
        holder.totalText.setText(CurrencyFormatter.format(history.getTotalAmount()));
        
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
        holder.dateText.setText(sdf.format(new Date(history.getDate())));

        holder.viewButton.setOnClickListener(v -> {
            if (listener != null) {
                listener.onViewClick(history);
            }
        });
    }

    @Override
    public int getItemCount() {
        return historyList != null ? historyList.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView titleText;
        TextView dateText;
        TextView totalText;
        TextView viewButton;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            titleText = itemView.findViewById(R.id.tvHistoryTitle);
            dateText = itemView.findViewById(R.id.tvHistoryDate);
            totalText = itemView.findViewById(R.id.tvHistoryTotal);
            viewButton = itemView.findViewById(R.id.btnViewHistory);
        }
    }
}

