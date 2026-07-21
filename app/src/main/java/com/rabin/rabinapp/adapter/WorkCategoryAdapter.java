package com.rabin.rabinapp.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.card.MaterialCardView;
import com.rabin.rabinapp.R;
import com.rabin.rabinapp.model.WorkDetail;
import com.rabin.rabinapp.utils.CurrencyFormatter;
import java.util.List;

public class WorkCategoryAdapter extends RecyclerView.Adapter<WorkCategoryAdapter.CategoryViewHolder> {
    private static final String TAG = "WorkCategoryAdapter";
    private List<WorkDetail.WorkCategory> categories;

    public WorkCategoryAdapter(List<WorkDetail.WorkCategory> categories) {
        this.categories = categories != null ? categories : new java.util.ArrayList<>();
        android.util.Log.d(TAG, "WorkCategoryAdapter initialized with " + this.categories.size() + " categories");
        for (int i = 0; i < this.categories.size(); i++) {
            WorkDetail.WorkCategory cat = this.categories.get(i);
            android.util.Log.d(TAG, "  Category #" + (i + 1) + ": " + cat.getKategori() + 
                          " (" + (cat.getItems() != null ? cat.getItems().size() : 0) + " items)");
        }
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_work_category, parent, false);
        return new CategoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        if (position < 0 || position >= categories.size()) {
            android.util.Log.e(TAG, "Invalid position: " + position + ", categories size: " + categories.size());
            return;
        }
        WorkDetail.WorkCategory category = categories.get(position);
        android.util.Log.d(TAG, "Binding category at position " + position + ": " + category.getKategori());
        holder.bind(category);
    }

    @Override
    public int getItemCount() {
        int count = categories.size();
        android.util.Log.d(TAG, "getItemCount() called, returning: " + count);
        return count;
    }

    static class CategoryViewHolder extends RecyclerView.ViewHolder {
        private TextView tvCategory;
        private RecyclerView rvWorkItems;
        private TextView tvSubtotalMaterial, tvSubtotalUpah, tvSubtotal;

        CategoryViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            rvWorkItems = itemView.findViewById(R.id.rvWorkItems);
            tvSubtotalMaterial = itemView.findViewById(R.id.tvSubtotalMaterial);
            tvSubtotalUpah = itemView.findViewById(R.id.tvSubtotalUpah);
            tvSubtotal = itemView.findViewById(R.id.tvSubtotal);
        }

        void bind(WorkDetail.WorkCategory category) {
            tvCategory.setText(category.getKategori());
            tvSubtotalMaterial.setText(CurrencyFormatter.format(category.getSubtotalMaterial()));
            tvSubtotalUpah.setText(CurrencyFormatter.format(category.getSubtotalUpah()));
            tvSubtotal.setText(CurrencyFormatter.format(category.getSubtotal()));

            // Log untuk debugging
            int itemCount = category.getItems() != null ? category.getItems().size() : 0;
            android.util.Log.d("WorkCategoryAdapter", "========================================");
            android.util.Log.d("WorkCategoryAdapter", "Binding category: " + category.getKategori());
            android.util.Log.d("WorkCategoryAdapter", "Items count: " + itemCount);
            
            if (category.getItems() != null) {
                for (int i = 0; i < category.getItems().size(); i++) {
                    WorkDetail.WorkItem item = category.getItems().get(i);
                    android.util.Log.d("WorkCategoryAdapter", "  Item #" + (i + 1) + ": " + item.getNama() + 
                              " (Material: " + (item.getMaterial() != null ? item.getMaterial().size() : 0) + 
                              ", Upah: " + (item.getUpah() != null ? item.getUpah().size() : 0) + ")");
                }
            }
            android.util.Log.d("WorkCategoryAdapter", "========================================");

            // Setup nested RecyclerView for work items
            if (category.getItems() != null && !category.getItems().isEmpty()) {
                rvWorkItems.setVisibility(View.VISIBLE);
                LinearLayoutManager layoutManager = new LinearLayoutManager(itemView.getContext());
                layoutManager.setOrientation(LinearLayoutManager.VERTICAL);
                rvWorkItems.setLayoutManager(layoutManager);
                rvWorkItems.setNestedScrollingEnabled(false);
                
                WorkItemAdapter adapter = new WorkItemAdapter(category.getItems());
                rvWorkItems.setAdapter(adapter);
                
                // Force update
                adapter.notifyDataSetChanged();
                rvWorkItems.post(() -> {
                    rvWorkItems.requestLayout();
                    android.util.Log.d("WorkCategoryAdapter", "WorkItems RecyclerView updated for category: " + category.getKategori() + 
                              ", Item count: " + adapter.getItemCount());
                });
            } else {
                rvWorkItems.setVisibility(View.GONE);
                android.util.Log.w("WorkCategoryAdapter", "Category '" + category.getKategori() + "' has no items!");
            }
        }
    }
}

