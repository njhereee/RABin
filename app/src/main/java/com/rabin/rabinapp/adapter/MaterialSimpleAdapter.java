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

public class MaterialSimpleAdapter extends RecyclerView.Adapter<MaterialSimpleAdapter.ViewHolder> {
    private List<MaterialItem> materials;
    private List<MaterialItem> materialsFiltered;
    private OnQuantityChangeListener listener;

    public interface OnQuantityChangeListener {
        void onQuantityChanged(int position, int quantity);
    }

    public MaterialSimpleAdapter(List<MaterialItem> materials, OnQuantityChangeListener listener) {
        this.materials = materials != null ? new ArrayList<>(materials) : new ArrayList<>();
        this.materialsFiltered = new ArrayList<>(this.materials);
        this.listener = listener;
    }

    public void filter(String query) {
        materialsFiltered.clear();
        if (query == null || query.trim().isEmpty()) {
            materialsFiltered.addAll(materials);
        } else {
            String lowerQuery = query.toLowerCase();
            for (MaterialItem item : materials) {
                if (item.getName().toLowerCase().contains(lowerQuery) ||
                    item.getCategory().toLowerCase().contains(lowerQuery) ||
                    item.getUnit().toLowerCase().contains(lowerQuery)) {
                    materialsFiltered.add(item);
                }
            }
        }
        notifyDataSetChanged();
    }

    public MaterialItem getItem(int position) {
        return materialsFiltered.get(position);
    }

    public int getOriginalPosition(int filteredPosition) {
        MaterialItem filteredItem = materialsFiltered.get(filteredPosition);
        return materials.indexOf(filteredItem);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_material_simple, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MaterialItem item = materialsFiltered.get(position);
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
        return materialsFiltered != null ? materialsFiltered.size() : 0;
    }

    public void updateMaterials(List<MaterialItem> newMaterials) {
        if (newMaterials == null) {
            newMaterials = new ArrayList<>();
        }
        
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
        
        this.materials.addAll(newMaterials);
        this.materialsFiltered.addAll(newMaterials);
        
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView nameText;
        TextView priceText;
        TextInputEditText quantityEdit;
        TextWatcher textWatcher;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            nameText = itemView.findViewById(R.id.tvMaterialName);
            priceText = itemView.findViewById(R.id.tvMaterialPrice);
            quantityEdit = itemView.findViewById(R.id.etQuantity);
        }
    }
}

