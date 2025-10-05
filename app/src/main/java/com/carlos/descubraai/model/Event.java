package com.carlos.descubraai.model;

import java.io.Serializable;

public class Event implements Serializable {
    public String id;
    public String name;
    public String date;
    public String location;
    public String imageUrl;
    public String description;
    public Double lat;
    public Double lng;

    public Event() {}

    public Event(String id, String name, String date, String location, String imageUrl, String description) {
        this.id = id;
        this.name = name;
        this.date = date;
        this.location = location;
        this.imageUrl = imageUrl;
        this.description = description;
    }
}
