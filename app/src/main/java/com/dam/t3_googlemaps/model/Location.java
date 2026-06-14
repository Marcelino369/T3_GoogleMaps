package com.dam.t3_googlemaps.model;

import java.time.LocalDate;
import java.time.LocalTime;

public class Location {
    private final String uid;
    private final String user_uid;
    private final double latitude;
    private final double longitude;
    private final String name;
    private final String country;
    private final String city;
    private final LocalDate visit_date;
    private final LocalTime visit_time;

    public Location(String uid, String user_uid, double latitude, double longitude, String name, String country, String city, LocalDate visit_date, LocalTime visit_time) {
        this.uid = uid;
        this.user_uid = user_uid;
        this.latitude = latitude;
        this.longitude = longitude;
        this.name = name;
        this.country = country;
        this.city = city;
        this.visit_date = visit_date;
        this.visit_time = visit_time;
    }

    public String getUid() {
        return uid;
    }

    public String getUser_uid() {
        return user_uid;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public String getName() {
        return name;
    }

    public String getCountry() {
        return country;
    }

    public String getCity() {
        return city;
    }

    public LocalDate getVisit_date() {
        return visit_date;
    }

    public LocalTime getVisit_time() {
        return visit_time;
    }
}
