package com.example.duanquanly.model;

public class Membership {
    public String id;
    public String projectId;
    public String userId;

    public Membership() {}

    public Membership(String id, String projectId, String userId) {
        this.id = id;
        this.projectId = projectId;
        this.userId = userId;
    }
}
