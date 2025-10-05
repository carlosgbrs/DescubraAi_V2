package com.carlos.descubraai.data.api;

import com.carlos.descubraai.model.Event;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.GET;

public interface EventApi {
    @GET("events.json")
    Call<List<Event>> getEvents();
}
