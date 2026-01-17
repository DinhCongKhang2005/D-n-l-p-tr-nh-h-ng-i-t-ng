package com.example.duanquanly.service;

import com.example.duanquanly.model.Project;
import com.example.duanquanly.model.User;
import com.example.duanquanly.repository.MembershipRepository;
import com.example.duanquanly.repository.ProjectRepository;
import com.example.duanquanly.repository.UserRepository;

import java.util.*;
import java.util.stream.Collectors;

public class MemberService {
    private final UserRepository userRepo;
    private final MembershipRepository membershipRepo;
    private final ProjectRepository projectRepo;

    public MemberService(UserRepository userRepo, MembershipRepository membershipRepo, ProjectRepository projectRepo) {
        this.userRepo = userRepo;
        this.membershipRepo = membershipRepo;
        this.projectRepo = projectRepo;
    }

    public List<User> listUsers() {
        return userRepo.findAll().stream()
                .sorted(Comparator.comparing(u -> u.username.toLowerCase()))
                .toList();
    }

    public List<User> membersOfProject(String projectId) {
        Set<String> userIds = membershipRepo.findByProjectId(projectId).stream().map(m -> m.userId).collect(Collectors.toSet());
        return userRepo.findAll().stream().filter(u -> userIds.contains(u.id)).toList();
    }

    public Map<String, List<Project>> projectMapByUser() {
        List<Project> projects = projectRepo.findAll();
        Map<String, Project> byId = projects.stream().collect(Collectors.toMap(p -> p.id, p -> p, (a, b) -> a));

        Map<String, List<Project>> map = new HashMap<>();
        for (var m : membershipRepo.findAll()) {
            Project p = byId.get(m.projectId);
            if (p == null) continue;
            map.computeIfAbsent(m.userId, k -> new ArrayList<>()).add(p);
        }
        // sort
        map.values().forEach(list -> list.sort(Comparator.comparing(x -> x.name.toLowerCase())));
        return map;
    }

    public User getUser(String id) {
        return userRepo.findById(id).orElse(null);
    }
}
