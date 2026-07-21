package com.rabin.rabinapp.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.card.MaterialCardView;
import com.rabin.rabinapp.R;
import com.rabin.rabinapp.database.entity.HouseType;
import com.rabin.rabinapp.utils.CurrencyFormatter;
import java.util.ArrayList;
import java.util.List;

public class HouseTypeAdapter extends RecyclerView.Adapter<HouseTypeAdapter.ViewHolder> {
    private List<HouseType> houseTypes;
    private OnHouseTypeClickListener listener;

    public interface OnHouseTypeClickListener {
        void onHouseTypeClick(HouseType houseType);
    }

    public HouseTypeAdapter(OnHouseTypeClickListener listener) {
        this.houseTypes = new ArrayList<>();
        this.listener = listener;
    }

    public void updateHouseTypes(List<HouseType> newHouseTypes) {
        android.util.Log.d("HouseTypeAdapter", "updateHouseTypes called with " + 
            (newHouseTypes != null ? newHouseTypes.size() : 0) + " items");
        this.houseTypes = newHouseTypes != null ? newHouseTypes : new ArrayList<>();
        android.util.Log.d("HouseTypeAdapter", "Notifying data set changed. Current item count: " + getItemCount());
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_house_type, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        HouseType houseType = houseTypes.get(position);
        holder.bind(houseType, listener);
    }

    @Override
    public int getItemCount() {
        return houseTypes.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private MaterialCardView cardView;
        private TextView tvType;
        private TextView tvDescription;
        private TextView tvLuas;
        private TextView tvKamar;
        private TextView tvTotalCost;
        private TextView tvMaterialCost;
        private TextView tvLaborCost;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardHouseType);
            tvType = itemView.findViewById(R.id.tvType);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvLuas = itemView.findViewById(R.id.tvLuas);
            tvKamar = itemView.findViewById(R.id.tvKamar);
            tvTotalCost = itemView.findViewById(R.id.tvTotalCost);
            tvMaterialCost = itemView.findViewById(R.id.tvMaterialCost);
            tvLaborCost = itemView.findViewById(R.id.tvLaborCost);
        }

        void bind(HouseType houseType, OnHouseTypeClickListener listener) {
            android.content.Context context = itemView.getContext();
            tvType.setText(houseType.getType());
            tvDescription.setText(houseType.getDeskripsi());
            tvLuas.setText(houseType.getLuasBangunan() + " " + houseType.getSatuanLuas());
            tvKamar.setText(context.getString(R.string.room_format, houseType.getKamarTidur(), houseType.getKamarMandi()));
            tvTotalCost.setText(context.getString(R.string.total_with_label, CurrencyFormatter.format(houseType.getTotalCost())));
            tvMaterialCost.setText(context.getString(R.string.material_with_label, CurrencyFormatter.format(houseType.getTotalMaterial())));
            tvLaborCost.setText(context.getString(R.string.labor_with_label, CurrencyFormatter.format(houseType.getTotalLabor())));

            cardView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onHouseTypeClick(houseType);
                }
            });
        }
    }
}

