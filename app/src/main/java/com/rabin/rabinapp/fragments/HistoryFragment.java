package com.rabin.rabinapp.fragments;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.rabin.rabinapp.MainActivity;
import com.rabin.rabinapp.R;
import com.rabin.rabinapp.adapter.HistoryAdapter;
import com.rabin.rabinapp.database.entity.History;
import com.rabin.rabinapp.viewmodel.HistoryViewModel;
import java.io.File;
import java.util.List;

public class HistoryFragment extends Fragment {
    private RecyclerView rvHistory;
    private TextView tvNoHistory;
    private HistoryViewModel viewModel;
    private HistoryAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_history, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        rvHistory = view.findViewById(R.id.rvHistory);
        tvNoHistory = view.findViewById(R.id.tvNoHistory);

        viewModel = new ViewModelProvider(this).get(HistoryViewModel.class);

        rvHistory.setLayoutManager(new LinearLayoutManager(requireContext()));

        viewModel.getHistoryList().observe(getViewLifecycleOwner(), historyList -> {
            if (historyList == null || historyList.isEmpty()) {
                tvNoHistory.setVisibility(View.VISIBLE);
                rvHistory.setVisibility(View.GONE);
            } else {
                tvNoHistory.setVisibility(View.GONE);
                rvHistory.setVisibility(View.VISIBLE);
                adapter = new HistoryAdapter(historyList, this::openHistoryDetail);
                rvHistory.setAdapter(adapter);
            }
        });
    }

    private void openHistoryDetail(History history) {
        // Navigate to HistoryDetailFragment
        if (getActivity() instanceof MainActivity) {
            HistoryDetailFragment detailFragment = new HistoryDetailFragment();
            Bundle bundle = new Bundle();
            bundle.putSerializable("history", history);
            detailFragment.setArguments(bundle);
            ((MainActivity) getActivity()).replaceFragment(detailFragment);
        }
    }
}

