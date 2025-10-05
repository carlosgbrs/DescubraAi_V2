package com.carlos.descubraai.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.carlos.descubraai.data.repo.EventRepository;
import com.carlos.descubraai.model.Event;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class HomeViewModel extends AndroidViewModel {
    private final EventRepository repo;
    private final MutableLiveData<List<Event>> events = new MutableLiveData<>(new ArrayList<>());
    private List<Event> all = new ArrayList<>();

    public HomeViewModel(@NonNull Application application) {
        super(application);
        repo = new EventRepository(application);
        load();
    }

    public void load() {
        new Thread(() -> {
            List<Event> list = repo.fetchEvents();
            all = list != null ? list : new ArrayList<>();
            events.postValue(all);
        }).start();
    }

    public LiveData<List<Event>> getEvents() { return events; }

    public void search(String q) {
        if (q == null || q.trim().isEmpty()) {
            events.postValue(all);
        } else {
            String s = q.toLowerCase();
            List<Event> filtered = new ArrayList<>();
            for (Event e : all) {
                if (e.name != null && e.name.toLowerCase().contains(s)) filtered.add(e);
            }
            events.postValue(filtered);
        }
    }

    public void filterToday() {
        List<Event> filtered = new ArrayList<>();
        for (Event e : all) { if (e.date != null && e.date.contains("Hoje")) filtered.add(e); }
        events.postValue(filtered);
    }

    public void filterWeekend() {
        List<Event> filtered = new ArrayList<>();
        for (Event e : all) { if (e.date != null && e.date.contains("Fim de semana")) filtered.add(e); }
        events.postValue(filtered);
    }

    public void addEventFromMap(String name, String date, String location, double lat, double lng) {
        String id = UUID.randomUUID().toString();
        Event e = new Event(id, name, date, location, "https://picsum.photos/800/400?random", "Evento adicionado pelo mapa.");
        e.lat = lat; e.lng = lng;
        repo.addLocalEvent(e);
        load();
    }

    public void toggleFavorite(String id) { repo.toggleFavorite(id); }
    public boolean isFavorite(String id) { return repo.isFavorite(id); }
}
