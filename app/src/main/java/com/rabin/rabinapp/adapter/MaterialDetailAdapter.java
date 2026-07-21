package com.rabin.rabinapp.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.rabin.rabinapp.R;
import com.rabin.rabinapp.model.WorkDetail;
import com.rabin.rabinapp.utils.CurrencyFormatter;
import java.util.List;

public class MaterialDetailAdapter extends RecyclerView.Adapter<MaterialDetailAdapter.MaterialViewHolder> {
    private List<WorkDetail.MaterialDetail> materials;

    public MaterialDetailAdapter(List<WorkDetail.MaterialDetail> materials) {
        this.materials = materials != null ? materials : new java.util.ArrayList<>();
    }

    @NonNull
    @Override
    public MaterialViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_material_detail, parent, false);
        return new MaterialViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MaterialViewHolder holder, int position) {
        WorkDetail.MaterialDetail material = materials.get(position);
        holder.bind(material);
    }

    @Override
    public int getItemCount() {
        return materials.size();
    }

    static class MaterialViewHolder extends RecyclerView.ViewHolder {
        private TextView tvJenis, tvVolume, tvHargaSatuan, tvJumlah;

        MaterialViewHolder(@NonNull View itemView) {
            super(itemView);
            tvJenis = itemView.findViewById(R.id.tvJenis);
            tvVolume = itemView.findViewById(R.id.tvVolume);
            tvHargaSatuan = itemView.findViewById(R.id.tvHargaSatuan);
            tvJumlah = itemView.findViewById(R.id.tvJumlah);
        }

        void bind(WorkDetail.MaterialDetail material) {
            tvJenis.setText(material.getJenis());
            tvVolume.setText(material.getVolume() + " " + material.getSatuan());
            tvHargaSatuan.setText(CurrencyFormatter.format(material.getHargaSatuan()));
            tvJumlah.setText(CurrencyFormatter.format(material.getJumlah()));
        }
    }
}

