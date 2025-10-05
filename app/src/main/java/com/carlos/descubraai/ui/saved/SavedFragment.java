package com.carlos.descubraai.ui.saved;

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

import com.carlos.descubraai.R;
import com.carlos.descubraai.model.Event;
import com.carlos.descubraai.ui.home.EventAdapter;
import com.carlos.descubraai.viewmodel.HomeViewModel;
import com.carlos.descubraai.viewmodel.SavedViewModel;

public class SavedFragment extends Fragment {
    private SavedViewModel vm;
    private EventAdapter adapter;
    private TextView tvEmpty;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_saved, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(v, savedInstanceState);
        vm = new ViewModelProvider(this).get(SavedViewModel.class);
        RecyclerView rv = v.findViewById(R.id.rvSaved);
        rv.setLayoutManager(new LinearLayoutManager(getContext()));
        tvEmpty = v.findViewById(R.id.tvEmpty);

        HomeViewModel home = new ViewModelProvider(requireActivity()).get(HomeViewModel.class);
        adapter = new EventAdapter(new EventAdapter.Listener() {
            @Override public void onClick(Event e) { /* sem navegação aqui */ }
            @Override public void onFavToggle(Event e) {
                home.toggleFavorite(e.id);
                vm.refresh();
            }
        }, id -> home.isFavorite(id));
        rv.setAdapter(adapter);

        vm.getSaved().observe(getViewLifecycleOwner(), list -> {
            adapter.submit(list);
            tvEmpty.setVisibility(list == null || list.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        if (vm != null) vm.refresh();
    }
}
