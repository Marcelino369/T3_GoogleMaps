package com.dam.t3_googlemaps.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.dam.t3_googlemaps.database.AppDatabase;
import com.dam.t3_googlemaps.model.AccessLog;
import com.dam.t3_googlemaps.model.Role;
import com.dam.t3_googlemaps.model.Status;
import com.dam.t3_googlemaps.model.User;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class AccessLogDao {
    private final AppDatabase appDatabase;

    public AccessLogDao(Context context) {
        this.appDatabase = new AppDatabase(context);
    }

    public void insertLog(AccessLog accessLog){
        SQLiteDatabase db = appDatabase.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put("uid", accessLog.getUid());
        values.put("user_uid", accessLog.getUser_uid());
        values.put("access_date", accessLog.getAccess_date().toString());
        values.put("access_time", accessLog.getAccess_time().toString());

        db.insert(AppDatabase.TABLE_ACCESS_LOGS, null, values);
    }

    public List<AccessLog> getAllAccessLogs(){
        List<AccessLog> accessLogList = new ArrayList<>();
        SQLiteDatabase db = appDatabase.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM "+ AppDatabase.TABLE_ACCESS_LOGS, null);

        if (cursor.moveToFirst()) {
            do {
                accessLogList.add(new AccessLog(
                        cursor.getString(0),
                        cursor.getString(1),
                        LocalDate.parse(cursor.getString(2)),
                        LocalTime.parse(cursor.getString(3))
                ));
            } while (cursor.moveToNext());
        }

        cursor.close();
        return accessLogList;
    }
}
