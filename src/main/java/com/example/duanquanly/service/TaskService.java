package com.example.duanquanly.service;

import com.example.duanquanly.core.Ids;
import com.example.duanquanly.model.Project;
import com.example.duanquanly.model.Task;
import com.example.duanquanly.model.enums.TaskStatus;
import com.example.duanquanly.repository.ProjectRepository;
import com.example.duanquanly.repository.TaskRepository;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

public class TaskService {
    private final TaskRepository taskRepo;
    private final ProjectRepository projectRepo;

    public TaskService(TaskRepository taskRepo, ProjectRepository projectRepo) {
        this.taskRepo = taskRepo;
        this.projectRepo = projectRepo;
    }

    public List<Task> listByProject(String projectId) {
        return taskRepo.findByProjectId(projectId).stream()
                .sorted(Comparator.comparing((Task t) -> t.status).thenComparing(t -> t.dueDate == null ? LocalDate.MAX : t.dueDate))
                .toList();
    }

    public Task create(String projectId, String title, String desc, String assigneeUserId, TaskStatus status, LocalDate dueDate) {
        Project p = projectRepo.findById(projectId).orElse(null);
        if (p == null) throw new IllegalArgumentException("Project not found");
        Task t = new Task(Ids.shortId("T"), projectId, title, desc, assigneeUserId, status, dueDate);
        taskRepo.save(t);
        return t;
    }

    public void update(Task t) {
        taskRepo.save(t);
    }

    public void delete(String taskId) {
        taskRepo.delete(taskId);
    }
}
