package com.carlos.descubraai.ui.detail;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.carlos.descubraai.R;
import com.carlos.descubraai.model.Event;
import com.carlos.descubraai.viewmodel.HomeViewModel;

public class EventDetailFragment extends Fragment {
    private Event event;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_event_detail, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(v, savedInstanceState);
        if (getArguments() != null) {
            event = (Event) getArguments().getSerializable("event");
        }
        ImageView img = v.findViewById(R.id.imgHeader);
        TextView name = v.findViewById(R.id.tvName);
        TextView info = v.findViewById(R.id.tvInfo);
        TextView desc = v.findViewById(R.id.tvDescription);
        Button btn = v.findViewById(R.id.btnSave);

        if (event != null) {
            Glide.with(this).load(event.imageUrl).into(img);
            name.setText(event.name);
            info.setText((event.date != null ? event.date : "") + " • " + (event.location != null ? event.location : ""));
            desc.setText(event.description != null ? event.description : "");
        }

        HomeViewModel vm = new ViewModelProvider(requireActivity()).get(HomeViewModel.class);
        btn.setOnClickListener(view -> {
            if (event != null) {
                vm.toggleFavorite(event.id);
                btn.setText("Salvo!");
                btn.setEnabled(false);
            }
        });
    }
}
