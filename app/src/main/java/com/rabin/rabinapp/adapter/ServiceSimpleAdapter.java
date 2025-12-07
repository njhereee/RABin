package com.rabin.rabinapp.adapter;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.textfield.TextInputEditText;
import com.rabin.rabinapp.R;
import com.rabin.rabinapp.model.ServiceItem;
import com.rabin.rabinapp.utils.CurrencyFormatter;
import java.util.ArrayList;
import java.util.List;

public class ServiceSimpleAdapter extends RecyclerView.Adapter<ServiceSimpleAdapter.ViewHolder> {
    private List<ServiceItem> services;
    private List<ServiceItem> servicesFiltered;
    private OnQuantityChangeListener listener;

    public interface OnQuantityChangeListener {
        void onQuantityChanged(int position, int quantity);
    }

    public ServiceSimpleAdapter(List<ServiceItem> services, OnQuantityChangeListener listener) {
        this.services = services != null ? new ArrayList<>(services) : new ArrayList<>();
        this.servicesFiltered = new ArrayList<>(this.services);
        this.listener = listener;
    }

    public void filter(String query) {
        servicesFiltered.clear();
        if (query == null || query.trim().isEmpty()) {
            servicesFiltered.addAll(services);
        } else {
            String lowerQuery = query.toLowerCase();
            for (ServiceItem item : services) {
                if (item.getName().toLowerCase().contains(lowerQuery) ||
                    item.getCategory().toLowerCase().contains(lowerQuery) ||
                    item.getUnit().toLowerCase().contains(lowerQuery)) {
                    servicesFiltered.add(item);
                }
            }
        }
        notifyDataSetChanged();
    }

    public ServiceItem getItem(int position) {
        return servicesFiltered.get(position);
    }

    public int getOriginalPosition(int filteredPosition) {
        ServiceItem filteredItem = servicesFiltered.get(filteredPosition);
        return services.indexOf(filteredItem);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_service_simple, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ServiceItem item = servicesFiltered.get(position);
        holder.nameText.setText(item.getName());
        holder.priceText.setText(CurrencyFormatter.format(item.getUnitPrice()) + " / " + item.getUnit());
        
        String quantityText = String.valueOf(item.getQuantity());
        if (!quantityText.equals(holder.quantityEdit.getText().toString())) {
            holder.quantityEdit.setText(quantityText);
        }

        holder.quantityEdit.removeTextChangedListener(holder.textWatcher);
        holder.textWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                try {
                    int quantity = s.toString().isEmpty() ? 0 : Integer.parseInt(s.toString());
                    item.setQuantity(quantity);
                    if (listener != null) {
                        int originalPosition = getOriginalPosition(position);
                        listener.onQuantityChanged(originalPosition, quantity);
                    }
                } catch (NumberFormatException e) {
                    item.setQuantity(0);
                    holder.quantityEdit.setText("0");
                }
            }
        };
        holder.quantityEdit.addTextChangedListener(holder.textWatcher);
    }

    @Override
    public int getItemCount() {
        return servicesFiltered != null ? servicesFiltered.size() : 0;
    }

    public void updateServices(List<ServiceItem> newServices) {
        android.util.Log.d("ServiceSimpleAdapter", "=== updateServices called ===");
        android.util.Log.d("ServiceSimpleAdapter", "newServices: " + (newServices != null ? newServices.size() + " items" : "null"));
        
        if (newServices == null) {
            newServices = new ArrayList<>();
            android.util.Log.w("ServiceSimpleAdapter", "newServices was null, using empty list");
        }
        
        if (this.services == null) {
            this.services = new ArrayList<>();
        } else {
            this.services.clear();
        }
        
        if (this.servicesFiltered == null) {
            this.servicesFiltered = new ArrayList<>();
        } else {
            this.servicesFiltered.clear();
        }
        
        this.services.addAll(newServices);
        this.servicesFiltered.addAll(newServices);
        
        android.util.Log.d("ServiceSimpleAdapter", "After update - services: " + this.services.size() + ", filtered: " + this.servicesFiltered.size());
        
        if (this.services.size() > 0) {
            android.util.Log.d("ServiceSimpleAdapter", "Sample services in adapter:");
            for (int i = 0; i < Math.min(3, this.services.size()); i++) {
                android.util.Log.d("ServiceSimpleAdapter", "  [" + i + "] " + this.services.get(i).getName());
            }
        }
        
        notifyDataSetChanged();
        android.util.Log.d("ServiceSimpleAdapter", "notifyDataSetChanged() called");
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView nameText;
        TextView priceText;
        TextInputEditText quantityEdit;
        TextWatcher textWatcher;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            nameText = itemView.findViewById(R.id.tvServiceName);
            priceText = itemView.findViewById(R.id.tvServicePrice);
            quantityEdit = itemView.findViewById(R.id.etQuantity);
        }
    }
}

