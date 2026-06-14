package com.dam.t3_googlemaps.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.dam.t3_googlemaps.database.AppDatabase;
import com.dam.t3_googlemaps.model.Role;
import com.dam.t3_googlemaps.model.Status;
import com.dam.t3_googlemaps.model.User;

import java.util.ArrayList;
import java.util.List;

public class UserDao {
    private final AppDatabase appDatabase;

    public UserDao(Context context) {
        this.appDatabase = new AppDatabase(context);
    }

    public long createUser(User user){
        SQLiteDatabase db = appDatabase.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put("uid", user.getUID());
        values.put("name", user.getName());
        values.put("email", user.getEmail());
        values.put("password", user.getPassword());
        values.put("role", user.getRole().name());
        values.put("status", user.getStatus().name());

        return db.insert(AppDatabase.TABLE_USERS, null, values);
    }

    public int updateUser(String UID, String name, String email, String password){
        SQLiteDatabase db = appDatabase.getWritableDatabase();
        ContentValues values = new ContentValues();

        String[] uid = new String[]{UID};

        values.put("name", name);
        values.put("email", email);
        values.put("password", password);

        return db.update(AppDatabase.TABLE_USERS, values, "uid = ?", uid);
    }

    public User login (String email, String password) {
        SQLiteDatabase db = appDatabase.getReadableDatabase();
        User loggedUser = null;
        String[] args = new String[]{email, password};

        Cursor cursor = db.rawQuery("SELECT * FROM "+ AppDatabase.TABLE_USERS + " " +
                "WHERE email = ? AND password = ?", args);

        if (cursor.moveToFirst()) {
            String UUID = cursor.getString(0);
            String userName = cursor.getString(1);
            String userEmail = cursor.getString(2);
            String userPassword = cursor.getString(3);
            Role userRole = Role.valueOf(cursor.getString(4));
            Status userStatus = Status.valueOf(cursor.getString(5));

            loggedUser = new User(UUID, userName, userEmail, userPassword, userRole, userStatus);
        }
        cursor.close();

        return loggedUser;
    }

    public User getUserByUID(String UID){
        SQLiteDatabase db = appDatabase.getReadableDatabase();
        User loggedUser = null;
        String[] args = new String[]{UID};

        Cursor cursor = db.rawQuery("SELECT * FROM "+ AppDatabase.TABLE_USERS + " " +
                "WHERE uid = ?", args);

        if (cursor.moveToFirst()) {
            String UUID = cursor.getString(0);
            String userName = cursor.getString(1);
            String userEmail = cursor.getString(2);
            String userPassword = cursor.getString(3);
            Role userRole = Role.valueOf(cursor.getString(4));
            Status userStatus = Status.valueOf(cursor.getString(5));

            loggedUser = new User(UUID, userName, userEmail, userPassword, userRole, userStatus);
        }
        cursor.close();

        return loggedUser;
    }

    public void updateStatus (String UID, Status status){
        SQLiteDatabase db = appDatabase.getWritableDatabase();
        ContentValues values = new ContentValues();

        String[] uid = new String[]{UID};
        values.put("status", status.name());

        db.update(AppDatabase.TABLE_USERS, values, "uid = ?", uid);
    }

    public List<User> getAllEmployees(){
        List<User> employeeList = new ArrayList<>();
        String[] role = new String[]{Role.EMPLOYEE.name()};

        SQLiteDatabase db = appDatabase.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM "+ AppDatabase.TABLE_USERS + " WHERE role = ?", role);

        if (cursor.moveToFirst()) {
            do {
                employeeList.add(new User(
                        cursor.getString(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getString(3),
                        Role.valueOf(cursor.getString(4)),
                        Status.valueOf(cursor.getString(5))
                ));
            } while (cursor.moveToNext());
        }

        cursor.close();

        return employeeList;
    }
}
