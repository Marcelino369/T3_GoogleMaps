package com.dam.t3_googlemaps.model;

import androidx.annotation.NonNull;

import java.time.LocalDate;
import java.time.LocalTime;

public class AccessLog {
    private final String uid;
    private final String user_uid;
    private final LocalDate access_date;
    private final LocalTime access_time;

    @NonNull
    @Override
    public String toString() {
        return String.format(
                java.util.Locale.getDefault(),
                "Acceso: %s - %s hrs",
                this.access_date.toString(),
                this.access_time.toString().substring(0, 8)
        );
    }

    public AccessLog(String uid, String user_uid, LocalDate access_date, LocalTime access_time) {
        this.uid = uid;
        this.user_uid = user_uid;
        this.access_date = access_date;
        this.access_time = access_time;
    }

    public String getUid() {
        return uid;
    }

    public String getUser_uid() {
        return user_uid;
    }

    public LocalDate getAccess_date() {
        return access_date;
    }

    public LocalTime getAccess_time() {
        return access_time;
    }
}
