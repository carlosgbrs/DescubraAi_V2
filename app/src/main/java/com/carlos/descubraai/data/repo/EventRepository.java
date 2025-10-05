package com.carlos.descubraai.data.repo;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.Nullable;

import com.carlos.descubraai.data.api.EventApi;
import com.carlos.descubraai.data.api.MockInterceptor;
import com.carlos.descubraai.model.Event;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import okhttp3.OkHttpClient;
import retrofit2.Call;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class EventRepository {
    private static final String PREF = "events_pref";
    private static final String KEY_FAVS = "favorites";
    private static final String KEY_LOCAL = "local_events";

    private final Context context;
    private final EventApi api;
    private final SharedPreferences sp;
    private final Gson gson = new Gson();

    public EventRepository(Context ctx) {
        this.context = ctx.getApplicationContext();
        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(new MockInterceptor(context))
                .build();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://mock.local/")
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        api = retrofit.create(EventApi.class);
        sp = context.getSharedPreferences(PREF, Context.MODE_PRIVATE);
    }

    public List<Event> fetchEvents() {
        try {
            Call<List<Event>> call = api.getEvents();
            List<Event> remote = call.execute().body();
            List<Event> local = getLocalEvents();
            List<Event> all = new ArrayList<>();
            if (remote != null) all.addAll(remote);
            if (local != null) all.addAll(local);
            return all;
        } catch (Exception e) {
            return getLocalEvents();
        }
    }

    public void toggleFavorite(String id) {
        Set<String> favs = new HashSet<>(sp.getStringSet(KEY_FAVS, new HashSet<>()));
        if (favs.contains(id)) favs.remove(id); else favs.add(id);
        sp.edit().putStringSet(KEY_FAVS, favs).apply();
    }

    public boolean isFavorite(String id) {
        Set<String> favs = sp.getStringSet(KEY_FAVS, new HashSet<>());
        return favs.contains(id);
    }

    public List<Event> getFavorites(List<Event> all) {
        Set<String> favs = sp.getStringSet(KEY_FAVS, new HashSet<>());
        List<Event> list = new ArrayList<>();
        for (Event e : all) if (favs.contains(e.id)) list.add(e);
        return list;
    }

    public void addLocalEvent(Event e) {
        List<Event> current = getLocalEvents();
        if (current == null) current = new ArrayList<>();
        current.add(e);
        saveLocalEvents(current);
    }

    @Nullable
    private List<Event> getLocalEvents() {
        String json = sp.getString(KEY_LOCAL, null);
        if (json == null) return new ArrayList<>();
        Type type = new TypeToken<List<Event>>(){}.getType();
        return gson.fromJson(json, type);
    }

    private void saveLocalEvents(List<Event> list) {
        sp.edit().putString(KEY_LOCAL, gson.toJson(list)).apply();
    }
}
