package com.carlos.descubraai.ui.home;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.carlos.descubraai.R;
import com.carlos.descubraai.model.Event;

import java.util.ArrayList;
import java.util.List;

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.VH> {
    public interface Listener {
        void onClick(Event e);
        void onFavToggle(Event e);
    }
    public interface FavChecker { boolean isFav(String id); }

    private List<Event> data = new ArrayList<>();
    private final Listener listener;
    private final FavChecker favChecker;

    public EventAdapter(Listener l, FavChecker fc) {
        this.listener = l;
        this.favChecker = fc;
    }

    public void submit(List<Event> list) {
        data = list != null ? list : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_event_card, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int i) {
        Event e = data.get(i);
        Glide.with(h.itemView).load(e.imageUrl).into(h.img);
        h.title.setText(e.name);
        h.meta.setText((e.date != null ? e.date : "") + " | " + (e.location != null ? e.location : ""));
        h.fav.setImageResource(favChecker.isFav(e.id) ? android.R.drawable.btn_star_big_on : android.R.drawable.btn_star_big_off);
        h.itemView.setOnClickListener(v -> listener.onClick(e));
        h.fav.setOnClickListener(v -> listener.onFavToggle(e));
    }

    @Override
    public int getItemCount() { return data.size(); }

    static class VH extends RecyclerView.ViewHolder {
        ImageView img, fav;
        TextView title, meta;
        VH(@NonNull View v) {
            super(v);
            img = v.findViewById(R.id.imgEvent);
            fav = v.findViewById(R.id.imgFav);
            title = v.findViewById(R.id.tvTitle);
            meta = v.findViewById(R.id.tvMeta);
        }
    }
}
