package com.example.duanquanly.service;

import com.example.duanquanly.model.Membership;
import com.example.duanquanly.model.Project;
import com.example.duanquanly.model.Task;
import com.example.duanquanly.model.User;
import com.example.duanquanly.model.enums.TaskStatus;
import com.example.duanquanly.repository.*;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class ReportService {
    private final ProjectRepository projectRepo;
    private final TaskRepository taskRepo;
    private final MembershipRepository membershipRepo;
    private final UserRepository userRepo;

    public ReportService(ProjectRepository projectRepo, TaskRepository taskRepo,
                         MembershipRepository membershipRepo, UserRepository userRepo) {
        this.projectRepo = projectRepo;
        this.taskRepo = taskRepo;
        this.membershipRepo = membershipRepo;
        this.userRepo = userRepo;
    }

    public List<Project> allProjects() {
        return projectRepo.findAll().stream()
                .sorted(Comparator.comparing(p -> p.name.toLowerCase()))
                .toList();
    }

    public Map<String, Integer> taskCountByStatus(String projectId) {
        Map<String, Integer> m = new LinkedHashMap<>();
        m.put("TODO", 0);
        m.put("IN_PROGRESS", 0);
        m.put("DONE", 0);

        for (Task t : taskRepo.findByProjectId(projectId)) {
            m.put(t.status.name(), m.getOrDefault(t.status.name(), 0) + 1);
        }
        return m;
    }

    public double progressRatio(String projectId) {
        List<Task> tasks = taskRepo.findByProjectId(projectId);
        if (tasks.isEmpty()) return 0.0;
        long done = tasks.stream().filter(t -> t.status == TaskStatus.DONE).count();
        return done * 1.0 / tasks.size();
    }

    public int overdueCount(String projectId) {
        LocalDate today = LocalDate.now();
        return (int) taskRepo.findByProjectId(projectId).stream()
                .filter(t -> t.dueDate != null && t.dueDate.isBefore(today) && t.status != TaskStatus.DONE)
                .count();
    }

    public List<User> members(String projectId) {
        Set<String> ids = membershipRepo.findByProjectId(projectId)
                .stream()
                .map(m -> m.userId)
                .collect(Collectors.toSet());

        return userRepo.findAll()
                .stream()
                .filter(u -> ids.contains(u.id))
                .collect(Collectors.toList());
    }

    public List<Task> tasks(String projectId) {
        return taskRepo.findByProjectId(projectId);
    }
}
