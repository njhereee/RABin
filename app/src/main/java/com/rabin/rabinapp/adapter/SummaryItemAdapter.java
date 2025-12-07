package com.rabin.rabinapp.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.rabin.rabinapp.R;
import com.rabin.rabinapp.model.SummaryItem;
import com.rabin.rabinapp.utils.CurrencyFormatter;
import java.util.List;

public class SummaryItemAdapter extends RecyclerView.Adapter<SummaryItemAdapter.ViewHolder> {
    private List<SummaryItem> items;
    private List<SummaryItem> itemsFiltered;

    public SummaryItemAdapter(List<SummaryItem> items) {
        this.items = items;
        this.itemsFiltered = items != null ? new java.util.ArrayList<>(items) : new java.util.ArrayList<>();
    }

    public void filter(String query) {
        itemsFiltered.clear();
        if (query == null || query.trim().isEmpty()) {
            itemsFiltered.addAll(items);
        } else {
            String lowerQuery = query.toLowerCase();
            for (SummaryItem item : items) {
                if (item.getName().toLowerCase().contains(lowerQuery) ||
                    item.getUnit().toLowerCase().contains(lowerQuery)) {
                    itemsFiltered.add(item);
                }
            }
        }
        notifyDataSetChanged();
    }

    public void updateItems(List<SummaryItem> newItems) {
        this.items = newItems;
        filter(""); // Reset filter
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_summary, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        SummaryItem item = itemsFiltered.get(position);
        holder.nameText.setText(item.getName());
        holder.unitText.setText(item.getUnit());
        holder.quantityText.setText(String.valueOf(item.getQuantity()));
        holder.priceText.setText(CurrencyFormatter.format(item.getUnitPrice()));
        holder.subtotalText.setText(CurrencyFormatter.format(item.getSubtotal()));
    }

    @Override
    public int getItemCount() {
        return itemsFiltered != null ? itemsFiltered.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView nameText;
        TextView unitText;
        TextView quantityText;
        TextView priceText;
        TextView subtotalText;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            nameText = itemView.findViewById(R.id.tvItemName);
            unitText = itemView.findViewById(R.id.tvItemUnit);
            quantityText = itemView.findViewById(R.id.tvItemQuantity);
            priceText = itemView.findViewById(R.id.tvItemPrice);
            subtotalText = itemView.findViewById(R.id.tvItemSubtotal);
        }
    }
}

