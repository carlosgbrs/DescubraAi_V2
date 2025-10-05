package com.carlos.descubraai.ui.home;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.carlos.descubraai.R;
import com.carlos.descubraai.model.Event;
import com.carlos.descubraai.viewmodel.HomeViewModel;

public class HomeFragment extends Fragment {
    private HomeViewModel vm;
    private EventAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(v, savedInstanceState);
        vm = new ViewModelProvider(requireActivity()).get(HomeViewModel.class);

        RecyclerView rv = v.findViewById(R.id.rvEvents);
        rv.setLayoutManager(new LinearLayoutManager(getContext()));

        adapter = new EventAdapter(new EventAdapter.Listener() {
            @Override public void onClick(Event e) {
                Bundle b = new Bundle();
                b.putSerializable("event", e);
                Navigation.findNavController(v).navigate(R.id.eventDetailFragment, b);
            }
            @Override public void onFavToggle(Event e) {
                vm.toggleFavorite(e.id);
                adapter.notifyDataSetChanged();
            }
        }, id -> vm.isFavorite(id));
        rv.setAdapter(adapter);

        vm.getEvents().observe(getViewLifecycleOwner(), list -> adapter.submit(list));

        EditText et = v.findViewById(R.id.etSearch);
        et.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) { vm.search(s.toString()); }
        });

        Button btnToday = v.findViewById(R.id.btnToday);
        Button btnWeekend = v.findViewById(R.id.btnWeekend);
        Button btnForYou = v.findViewById(R.id.btnForYou);

        btnToday.setOnClickListener(view -> vm.filterToday());
        btnWeekend.setOnClickListener(view -> vm.filterWeekend());
        btnForYou.setOnClickListener(view -> vm.load());
    }
}
