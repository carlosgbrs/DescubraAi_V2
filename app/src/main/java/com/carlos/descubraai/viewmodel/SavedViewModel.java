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

public class SavedViewModel extends AndroidViewModel {
    private final EventRepository repo;
    private final MutableLiveData<List<Event>> saved = new MutableLiveData<>(new ArrayList<>());

    public SavedViewModel(@NonNull Application application) {
        super(application);
        repo = new EventRepository(application);
        refresh();
    }

    public LiveData<List<Event>> getSaved() { return saved; }

    public void refresh() {
        new Thread(() -> {
            List<Event> all = repo.fetchEvents();
            List<Event> favs = repo.getFavorites(all != null ? all : new ArrayList<>());
            saved.postValue(favs);
        }).start();
    }
}
