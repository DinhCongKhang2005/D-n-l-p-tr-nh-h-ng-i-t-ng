package com.example.duanquanly.model;

import com.example.duanquanly.model.enums.TaskStatus;

import java.time.LocalDate;

public class Task {
    public String id;
    public String projectId;
    public String title;
    public String description;
    public String assigneeUserId; // can be null
    public TaskStatus status;
    public LocalDate dueDate; // can be null

    public Task() {}

    public Task(String id, String projectId, String title, String description,
                String assigneeUserId, TaskStatus status, LocalDate dueDate) {
        this.id = id;
        this.projectId = projectId;
        this.title = title;
        this.description = description;
        this.assigneeUserId = assigneeUserId;
        this.status = status;
        this.dueDate = dueDate;
    }
}
