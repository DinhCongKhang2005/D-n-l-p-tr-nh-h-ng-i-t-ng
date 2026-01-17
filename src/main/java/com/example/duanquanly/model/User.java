package com.example.duanquanly.model;

import com.example.duanquanly.model.enums.Role;

public class User {
    public String id;
    public String username;
    public String password;
    public Role role;
    public String position;

    public User() {}

    public User(String id, String username, String password, Role role, String position) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.role = role;
        this.position = position;
    }
}
