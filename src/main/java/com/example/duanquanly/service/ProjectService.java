package com.example.duanquanly.service;

import com.example.duanquanly.core.Ids;
import com.example.duanquanly.model.Membership;
import com.example.duanquanly.model.Project;
import com.example.duanquanly.repository.MembershipRepository;
import com.example.duanquanly.repository.ProjectRepository;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

public class ProjectService {
    private final ProjectRepository projectRepo;
    private final MembershipRepository membershipRepo;

    public ProjectService(ProjectRepository projectRepo, MembershipRepository membershipRepo) {
        this.projectRepo = projectRepo;
        this.membershipRepo = membershipRepo;
    }

    public List<Project> listProjects() {
        return projectRepo.findAll().stream()
                .sorted(Comparator.comparing(p -> p.startDate == null ? LocalDate.MIN : p.startDate, Comparator.reverseOrder()))
                .toList();
    }

    public Project create(String name, String desc, LocalDate startDate) {
        Project p = new Project(Ids.shortId("P"), name, desc, startDate);
        projectRepo.save(p);
        return p;
    }

    public void update(Project p) {
        projectRepo.save(p);
    }

    public void delete(String projectId) {
        membershipRepo.deleteByProject(projectId);
        projectRepo.delete(projectId);
    }

    public Project get(String id) {
        return projectRepo.findById(id).orElse(null);
    }

    public void addMember(String projectId, String userId) {
        boolean exists = membershipRepo.findAll().stream()
                .anyMatch(m -> m.projectId.equals(projectId) && m.userId.equals(userId));
        if (exists) return;
        membershipRepo.save(new Membership(Ids.shortId("M"), projectId, userId));
    }

    public void removeMember(String projectId, String userId) {
        membershipRepo.deleteByProjectUser(projectId, userId);
    }
}
