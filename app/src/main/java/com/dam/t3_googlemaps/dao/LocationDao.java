package com.dam.t3_googlemaps.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.dam.t3_googlemaps.database.AppDatabase;
import com.dam.t3_googlemaps.model.Location;
import com.dam.t3_googlemaps.model.User;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class LocationDao {
    private final AppDatabase appDatabase;

    public LocationDao(Context context) {
        this.appDatabase = new AppDatabase(context);
    }

    public long insertLocation(Location location){
        SQLiteDatabase db = appDatabase.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put("uid", location.getUid());
        values.put("user_uid", location.getUser_uid());
        values.put("latitude", location.getLatitude());
        values.put("longitude", location.getLongitude());
        values.put("name", location.getName());
        values.put("country", location.getCountry());
        values.put("city", location.getCity());
        values.put("visit_date", location.getVisit_date().toString());
        values.put("visit_time", location.getVisit_time().toString());

        return db.insert(AppDatabase.TABLE_LOCATIONS, null, values);
    }

    public List<Location> getLocationsByUser(String userUid) {
        List<Location> locationList = new ArrayList<>();
        SQLiteDatabase db = appDatabase.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + AppDatabase.TABLE_LOCATIONS + " WHERE user_uid = ?",
                new String[]{userUid}
        );

        if (cursor.moveToFirst()) {
            do {
                locationList.add(new Location(
                        cursor.getString(0),
                        cursor.getString(1),
                        cursor.getDouble(2),
                        cursor.getDouble(3),
                        cursor.getString(4),
                        cursor.getString(5),
                        cursor.getString(6),
                        LocalDate.parse(cursor.getString(7)),
                        LocalTime.parse(cursor.getString(8))
                ));
            } while (cursor.moveToNext());
        }

        cursor.close();
        return locationList;
    }

    public List<Location> getAllLocations() {
        List<Location> locationList = new ArrayList<>();
        SQLiteDatabase db = appDatabase.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + AppDatabase.TABLE_LOCATIONS,
                null
        );

        if (cursor.moveToFirst()) {
            do {
                locationList.add(new Location(
                        cursor.getString(0),
                        cursor.getString(1),
                        cursor.getDouble(2),
                        cursor.getDouble(3),
                        cursor.getString(4),
                        cursor.getString(5),
                        cursor.getString(6),
                        LocalDate.parse(cursor.getString(7)),
                        LocalTime.parse(cursor.getString(8))
                ));
            } while (cursor.moveToNext());
        }

        cursor.close();
        return locationList;
    }


}
