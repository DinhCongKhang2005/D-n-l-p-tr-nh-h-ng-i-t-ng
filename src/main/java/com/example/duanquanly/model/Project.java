package com.example.duanquanly.model;

import java.time.LocalDate;

public class Project {
    public String id;
    public String name;
    public String description;
    public LocalDate startDate;

    public Project() {}

    public Project(String id, String name, String description, LocalDate startDate) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.startDate = startDate;
    }
}
