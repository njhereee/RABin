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

public class LaborDetailAdapter extends RecyclerView.Adapter<LaborDetailAdapter.LaborViewHolder> {
    private List<WorkDetail.LaborDetail> labors;

    public LaborDetailAdapter(List<WorkDetail.LaborDetail> labors) {
        this.labors = labors != null ? labors : new java.util.ArrayList<>();
    }

    @NonNull
    @Override
    public LaborViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_labor_detail, parent, false);
        return new LaborViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LaborViewHolder holder, int position) {
        WorkDetail.LaborDetail labor = labors.get(position);
        holder.bind(labor);
    }

    @Override
    public int getItemCount() {
        return labors.size();
    }

    static class LaborViewHolder extends RecyclerView.ViewHolder {
        private TextView tvJenis, tvVolume, tvHargaSatuan, tvJumlah;

        LaborViewHolder(@NonNull View itemView) {
            super(itemView);
            tvJenis = itemView.findViewById(R.id.tvJenis);
            tvVolume = itemView.findViewById(R.id.tvVolume);
            tvHargaSatuan = itemView.findViewById(R.id.tvHargaSatuan);
            tvJumlah = itemView.findViewById(R.id.tvJumlah);
        }

        void bind(WorkDetail.LaborDetail labor) {
            tvJenis.setText(labor.getJenis());
            tvVolume.setText(labor.getVolume() + " " + labor.getSatuan());
            tvHargaSatuan.setText(CurrencyFormatter.format(labor.getHargaSatuan()));
            tvJumlah.setText(CurrencyFormatter.format(labor.getJumlah()));
        }
    }
}

