package com.dam.t3_googlemaps.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

import com.dam.t3_googlemaps.model.Role;
import com.dam.t3_googlemaps.model.Status;
import com.dam.t3_googlemaps.model.User;

import java.util.UUID;

public class AppDatabase extends SQLiteOpenHelper {
    private static final String DB_NAME = "T3-GoogleMaps.db";
    private static final int DB_VERSION = 1;

    public static final String TABLE_USERS = "users";
    public static final String TABLE_LOCATIONS = "locations";
    public static final String TABLE_ACCESS_LOGS = "access_logs";

    public AppDatabase(@Nullable Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTableUsers = "CREATE TABLE "+ TABLE_USERS + "(" +
                "uid TEXT PRIMARY KEY," +
                "name TEXT NOT NULL," +
                "email TEXT NOT NULL UNIQUE," +
                "password TEXT NOT NULL," +
                "role TEXT NOT NULL," +
                "status TEXT NOT NULL)";

        db.execSQL(createTableUsers);

        String createTableLocation = "CREATE TABLE "+ TABLE_LOCATIONS + "(" +
                "uid TEXT PRIMARY KEY," +
                "user_uid TEXT NOT NULL REFERENCES " + TABLE_USERS +" (uid)," +
                "latitude REAL NOT NULL," +
                "longitude REAL NOT NULL," +
                "name TEXT NOT NULL," +
                "country TEXT NOT NULL," +
                "city TEXT NOT NULL," +
                "visit_date TEXT NOT NULL," +
                "visit_time TEXT NOT NULL)";

        db.execSQL(createTableLocation);

        String createTableAccessLog = "CREATE TABLE "+ TABLE_ACCESS_LOGS + "(" +
                "uid TEXT PRIMARY KEY," +
                "user_uid TEXT NOT NULL REFERENCES " + TABLE_USERS +" (uid)," +
                "access_date TEXT NOT NULL," +
                "access_time TEXT NOT NULL)";

        db.execSQL(createTableAccessLog);

        ContentValues values = new ContentValues();
        String uid = UUID.randomUUID().toString();

        User admin = new User(uid, "Paula", "adminPaula@email.com", "123456", Role.ADMIN, Status.ACTIVE);
        values.put("uid", uid);
        values.put("name", admin.getName());
        values.put("email", admin.getEmail());
        values.put("password", admin.getPassword());
        values.put("role", admin.getRole().name());
        values.put("status", admin.getStatus().name());

        db.insert(TABLE_USERS, null, values);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
    }
}
