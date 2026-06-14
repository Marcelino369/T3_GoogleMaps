package com.dam.t3_googlemaps.model;

import java.util.UUID;

public class User {

    private final String UID;
    private final String name;
    private final String email;
    private final String password;
    private final Role role;
    private final Status status;

    public User(String UID, String name, String email, String password, Role role, Status status) {
        this.UID = UID;
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
        this.status = status;
    }

    public User(String name, String email, String password) {
        this.UID = UUID.randomUUID().toString();
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = Role.EMPLOYEE;
        this.status = Status.ACTIVE;
    }

    public String getUID() {
        return UID;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public Role getRole() {
        return role;
    }

    public Status getStatus() {
        return status;
    }
}
