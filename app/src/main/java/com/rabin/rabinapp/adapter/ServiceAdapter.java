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
import java.util.List;

public class ServiceAdapter extends RecyclerView.Adapter<ServiceAdapter.ViewHolder> {
    private List<ServiceItem> services;
    private List<ServiceItem> servicesFiltered;
    private OnQuantityChangeListener listener;

    public interface OnQuantityChangeListener {
        void onQuantityChanged(int position, int quantity);
    }

    public ServiceAdapter(List<ServiceItem> services, OnQuantityChangeListener listener) {
        this.services = services;
        this.servicesFiltered = services != null ? new java.util.ArrayList<>(services) : new java.util.ArrayList<>();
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
                .inflate(R.layout.item_service, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ServiceItem item = servicesFiltered.get(position);
        holder.nameText.setText(item.getName());
        holder.unitText.setText("Unit: " + item.getUnit());
        holder.priceText.setText(CurrencyFormatter.format(item.getUnitPrice()) + " / " + item.getUnit());
        String quantityText = String.valueOf(item.getQuantity());
        if (!quantityText.equals(holder.quantityEdit.getText().toString())) {
            holder.quantityEdit.setText(quantityText);
        }

        // Clear previous listeners to avoid duplicate calls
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
        int count = servicesFiltered != null ? servicesFiltered.size() : 0;
        android.util.Log.d("ServiceAdapter", "getItemCount: " + count);
        return count;
    }

    public void updateServices(List<ServiceItem> newServices) {
        if (newServices == null) {
            newServices = new java.util.ArrayList<>();
        }
        
        // Prevent update if RecyclerView is computing layout
        if (servicesFiltered != null && servicesFiltered.size() == newServices.size()) {
            // Check if data is actually different
            boolean isDifferent = false;
            if (services != null && services.size() == newServices.size()) {
                for (int i = 0; i < newServices.size(); i++) {
                    if (i >= services.size() || !services.get(i).getName().equals(newServices.get(i).getName())) {
                        isDifferent = true;
                        break;
                    }
                }
            } else {
                isDifferent = true;
            }
            
            if (!isDifferent) {
                android.util.Log.d("ServiceAdapter", "Data unchanged, skipping update");
                return;
            }
        }
        
        // CLEAR before adding to prevent duplication
        if (this.services == null) {
            this.services = new java.util.ArrayList<>();
        } else {
            this.services.clear();
        }
        
        if (this.servicesFiltered == null) {
            this.servicesFiltered = new java.util.ArrayList<>();
        } else {
            this.servicesFiltered.clear();
        }
        
        // Add all new data
        this.services.addAll(newServices);
        this.servicesFiltered.addAll(newServices);
        
        // Only notify if not in layout pass
        android.util.Log.d("ServiceAdapter", "Updated services: " + this.services.size() + " items");
        
        // Post to main thread and check if RecyclerView is computing layout
        android.os.Handler mainHandler = new android.os.Handler(android.os.Looper.getMainLooper());
        mainHandler.post(() -> {
            // Check if RecyclerView is computing layout - if so, delay notification
            try {
                notifyDataSetChanged();
            } catch (Exception e) {
                android.util.Log.w("ServiceAdapter", "Error notifying adapter: " + e.getMessage());
                // Retry after short delay
                mainHandler.postDelayed(() -> {
                    try {
                        notifyDataSetChanged();
                    } catch (Exception e2) {
                        android.util.Log.e("ServiceAdapter", "Failed to notify adapter: " + e2.getMessage());
                    }
                }, 100);
            }
        });
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView nameText;
        TextView unitText;
        TextView priceText;
        TextInputEditText quantityEdit;
        TextWatcher textWatcher;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            nameText = itemView.findViewById(R.id.tvServiceName);
            unitText = itemView.findViewById(R.id.tvServiceUnit);
            priceText = itemView.findViewById(R.id.tvServicePrice);
            quantityEdit = itemView.findViewById(R.id.etServiceQuantity);
        }
    }
}

