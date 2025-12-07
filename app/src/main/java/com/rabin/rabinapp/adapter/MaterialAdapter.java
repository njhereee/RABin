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
import com.rabin.rabinapp.model.MaterialItem;
import com.rabin.rabinapp.utils.CurrencyFormatter;
import java.util.ArrayList;
import java.util.List;

public class MaterialAdapter extends RecyclerView.Adapter<MaterialAdapter.ViewHolder> {
    private static final int MAX_ITEMS = 1000; // Hard limit to prevent OOM
    private List<MaterialItem> materials;
    private List<MaterialItem> materialsFiltered;
    private OnQuantityChangeListener listener;

    public interface OnQuantityChangeListener {
        void onQuantityChanged(int position, int quantity);
    }

    public MaterialAdapter(List<MaterialItem> materials, OnQuantityChangeListener listener) {
        // Limit initial data to prevent OOM
        if (materials != null && materials.size() > MAX_ITEMS) {
            this.materials = new ArrayList<>(materials.subList(0, MAX_ITEMS));
            this.materialsFiltered = new ArrayList<>(this.materials);
        } else {
            this.materials = materials != null ? new ArrayList<>(materials) : new ArrayList<>();
            this.materialsFiltered = new ArrayList<>(this.materials);
        }
        this.listener = listener;
    }

    public void filter(String query) {
        if (materialsFiltered == null) {
            materialsFiltered = new ArrayList<>();
        }
        materialsFiltered.clear();
        
        if (materials == null || materials.isEmpty()) {
            return;
        }
        
        if (query == null || query.trim().isEmpty()) {
            // Limit to prevent OOM
            if (materials.size() > MAX_ITEMS) {
                materialsFiltered.addAll(materials.subList(0, MAX_ITEMS));
            } else {
                materialsFiltered.addAll(materials);
            }
        } else {
            String lowerQuery = query.toLowerCase();
            int count = 0;
            for (MaterialItem item : materials) {
                if (count >= MAX_ITEMS) break;
                if (item.getName().toLowerCase().contains(lowerQuery) ||
                    item.getCategory().toLowerCase().contains(lowerQuery) ||
                    item.getUnit().toLowerCase().contains(lowerQuery)) {
                    materialsFiltered.add(item);
                    count++;
                }
            }
        }
        
        // Post to main thread to avoid calling during layout
        android.os.Handler handler = new android.os.Handler(android.os.Looper.getMainLooper());
        handler.post(() -> {
            try {
                notifyDataSetChanged();
            } catch (Exception e) {
                // Silently fail to prevent OOM
            }
        });
    }

    public MaterialItem getItem(int position) {
        if (materialsFiltered == null || position < 0 || position >= materialsFiltered.size()) {
            return null;
        }
        return materialsFiltered.get(position);
    }

    public int getOriginalPosition(int filteredPosition) {
        if (materialsFiltered == null || filteredPosition < 0 || filteredPosition >= materialsFiltered.size()) {
            return -1;
        }
        MaterialItem filteredItem = materialsFiltered.get(filteredPosition);
        if (materials == null) {
            return -1;
        }
        return materials.indexOf(filteredItem);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_material, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        if (materialsFiltered == null || position < 0 || position >= materialsFiltered.size()) {
            return;
        }
        MaterialItem item = materialsFiltered.get(position);
        if (item == null) {
            return;
        }
        
        // Set text safely
        String name = item.getName();
        if (name != null && holder.nameText != null) {
            holder.nameText.setText(name);
        }
        
        String unit = item.getUnit();
        if (unit != null && holder.unitText != null) {
            holder.unitText.setText("Unit: " + unit);
        }
        
        if (holder.priceText != null) {
            double price = item.getUnitPrice();
            String priceStr = CurrencyFormatter.format(price);
            if (unit != null) {
                holder.priceText.setText(priceStr + " / " + unit);
            } else {
                holder.priceText.setText(priceStr);
            }
        }
        
        if (holder.quantityEdit != null) {
            int quantity = item.getQuantity();
            String currentText = holder.quantityEdit.getText() != null ? holder.quantityEdit.getText().toString() : "";
            String quantityText = String.valueOf(quantity);
            if (!quantityText.equals(currentText)) {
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
                        int qty = s.toString().isEmpty() ? 0 : Integer.parseInt(s.toString());
                        item.setQuantity(qty);
                        if (listener != null) {
                            int originalPosition = getOriginalPosition(position);
                            if (originalPosition >= 0) {
                                listener.onQuantityChanged(originalPosition, qty);
                            }
                        }
                    } catch (NumberFormatException e) {
                        item.setQuantity(0);
                        if (holder.quantityEdit != null) {
                            holder.quantityEdit.setText("0");
                        }
                    }
                }
            };
            holder.quantityEdit.addTextChangedListener(holder.textWatcher);
        }
    }

    @Override
    public int getItemCount() {
        // Ultra-simple implementation - absolutely no string operations
        // This method is called very frequently during layout, must be extremely fast
        try {
            if (materialsFiltered == null) {
                return 0;
            }
            int size = materialsFiltered.size();
            // Hard limit to prevent OOM
            if (size > MAX_ITEMS) {
                return MAX_ITEMS;
            }
            return size;
        } catch (OutOfMemoryError e) {
            // If OOM occurs, return 0 to prevent further issues
            return 0;
        } catch (Exception e) {
            // Any other exception, return 0
            return 0;
        }
    }

    public void updateMaterials(List<MaterialItem> newMaterials) {
        if (newMaterials == null) {
            newMaterials = new ArrayList<>();
        }
        
        // Limit to prevent OOM
        if (newMaterials.size() > MAX_ITEMS) {
            newMaterials = new ArrayList<>(newMaterials.subList(0, MAX_ITEMS));
        }
        
        // Prevent update if RecyclerView is computing layout
        if (materialsFiltered != null && materialsFiltered.size() == newMaterials.size()) {
            // Quick check - only compare first few items
            boolean isDifferent = false;
            if (materials != null && materials.size() == newMaterials.size()) {
                int checkCount = Math.min(10, newMaterials.size()); // Only check first 10 items
                for (int i = 0; i < checkCount; i++) {
                    if (i >= materials.size() || !materials.get(i).getName().equals(newMaterials.get(i).getName())) {
                        isDifferent = true;
                        break;
                    }
                }
            } else {
                isDifferent = true;
            }
            
            if (!isDifferent) {
                return; // Data unchanged, skip update
            }
        }
        
        // CLEAR before adding to prevent duplication
        if (this.materials == null) {
            this.materials = new ArrayList<>();
        } else {
            this.materials.clear();
        }
        
        if (this.materialsFiltered == null) {
            this.materialsFiltered = new ArrayList<>();
        } else {
            this.materialsFiltered.clear();
        }
        
        // Add all new data
        this.materials.addAll(newMaterials);
        this.materialsFiltered.addAll(newMaterials);
        
        // Post to main thread to avoid calling during layout
        android.os.Handler mainHandler = new android.os.Handler(android.os.Looper.getMainLooper());
        mainHandler.post(() -> {
            try {
                notifyDataSetChanged();
            } catch (Exception e) {
                // Silently fail to prevent OOM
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
            nameText = itemView.findViewById(R.id.tvMaterialName);
            unitText = itemView.findViewById(R.id.tvMaterialUnit);
            priceText = itemView.findViewById(R.id.tvMaterialPrice);
            quantityEdit = itemView.findViewById(R.id.etMaterialQuantity);
        }
    }
}
