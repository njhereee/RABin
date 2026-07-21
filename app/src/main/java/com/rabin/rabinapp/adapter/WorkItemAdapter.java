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

public class WorkItemAdapter extends RecyclerView.Adapter<WorkItemAdapter.ItemViewHolder> {
    private List<WorkDetail.WorkItem> items;

    public WorkItemAdapter(List<WorkDetail.WorkItem> items) {
        this.items = items != null ? items : new java.util.ArrayList<>();
        android.util.Log.d("WorkItemAdapter", "WorkItemAdapter initialized with " + this.items.size() + " items");
        for (int i = 0; i < this.items.size(); i++) {
            WorkDetail.WorkItem item = this.items.get(i);
            android.util.Log.d("WorkItemAdapter", "  Item #" + (i + 1) + ": " + item.getNama());
        }
    }

    @NonNull
    @Override
    public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_work_item, parent, false);
        return new ItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ItemViewHolder holder, int position) {
        WorkDetail.WorkItem item = items.get(position);
        holder.bind(item);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ItemViewHolder extends RecyclerView.ViewHolder {
        private TextView tvItemName, tvVolume, tvTotalMaterial, tvTotalUpah, tvTotal;
        private RecyclerView rvMaterials, rvLabors;

        ItemViewHolder(@NonNull View itemView) {
            super(itemView);
            tvItemName = itemView.findViewById(R.id.tvItemName);
            tvVolume = itemView.findViewById(R.id.tvVolume);
            tvTotalMaterial = itemView.findViewById(R.id.tvTotalMaterial);
            tvTotalUpah = itemView.findViewById(R.id.tvTotalUpah);
            tvTotal = itemView.findViewById(R.id.tvTotal);
            rvMaterials = itemView.findViewById(R.id.rvMaterials);
            rvLabors = itemView.findViewById(R.id.rvLabors);
        }

        void bind(WorkDetail.WorkItem item) {
            tvItemName.setText(item.getNama());
            tvVolume.setText(item.getVolume() + " " + item.getSatuan());
            tvTotalMaterial.setText(CurrencyFormatter.format(item.getTotalMaterial()));
            tvTotalUpah.setText(CurrencyFormatter.format(item.getTotalUpah()));
            tvTotal.setText(CurrencyFormatter.format(item.getTotal()));

            // Log untuk debugging
            int materialCount = item.getMaterial() != null ? item.getMaterial().size() : 0;
            int upahCount = item.getUpah() != null ? item.getUpah().size() : 0;
            android.util.Log.d("WorkItemAdapter", "Binding item: " + item.getNama() + 
                          " - Materials: " + materialCount + ", Upah: " + upahCount);

            // Setup materials RecyclerView
            if (item.getMaterial() != null && !item.getMaterial().isEmpty()) {
                rvMaterials.setVisibility(View.VISIBLE);
                LinearLayoutManager materialLayoutManager = new LinearLayoutManager(itemView.getContext());
                materialLayoutManager.setOrientation(LinearLayoutManager.VERTICAL);
                rvMaterials.setLayoutManager(materialLayoutManager);
                rvMaterials.setNestedScrollingEnabled(false);
                
                MaterialDetailAdapter materialAdapter = new MaterialDetailAdapter(item.getMaterial());
                rvMaterials.setAdapter(materialAdapter);
                materialAdapter.notifyDataSetChanged();
                
                android.util.Log.d("WorkItemAdapter", "Material RecyclerView set with " + item.getMaterial().size() + " items");
            } else {
                rvMaterials.setVisibility(View.GONE);
                android.util.Log.d("WorkItemAdapter", "No materials for item: " + item.getNama());
            }

            // Setup labors RecyclerView
            if (item.getUpah() != null && !item.getUpah().isEmpty()) {
                rvLabors.setVisibility(View.VISIBLE);
                LinearLayoutManager laborLayoutManager = new LinearLayoutManager(itemView.getContext());
                laborLayoutManager.setOrientation(LinearLayoutManager.VERTICAL);
                rvLabors.setLayoutManager(laborLayoutManager);
                rvLabors.setNestedScrollingEnabled(false);
                
                LaborDetailAdapter laborAdapter = new LaborDetailAdapter(item.getUpah());
                rvLabors.setAdapter(laborAdapter);
                laborAdapter.notifyDataSetChanged();
                
                android.util.Log.d("WorkItemAdapter", "Labor RecyclerView set with " + item.getUpah().size() + " items");
            } else {
                rvLabors.setVisibility(View.GONE);
                android.util.Log.d("WorkItemAdapter", "No labors for item: " + item.getNama());
            }
        }
    }
}

