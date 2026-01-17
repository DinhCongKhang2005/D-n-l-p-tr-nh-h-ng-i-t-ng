package com.example.duanquanly.repository;

import com.example.duanquanly.model.Membership;
import com.fasterxml.jackson.core.type.TypeReference;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class MembershipRepository {
    private static final String FILE = "memberships.json";
    private final JsonStore store;

    public MembershipRepository(JsonStore store) {
        this.store = store;
    }

    public List<Membership> findAll() {
        return store.readList(FILE, new TypeReference<List<Membership>>() {});
    }

    public List<Membership> findByProjectId(String projectId) {
        return findAll().stream().filter(m -> m.projectId.equals(projectId)).collect(Collectors.toList());
    }

    public List<Membership> findByUserId(String userId) {
        return findAll().stream().filter(m -> m.userId.equals(userId)).collect(Collectors.toList());
    }

    public void save(Membership m) {
        List<Membership> all = new ArrayList<>(findAll());
        all.removeIf(x -> x.id.equals(m.id));
        all.add(m);
        store.writeList(FILE, all);
    }

    public void delete(String id) {
        List<Membership> all = new ArrayList<>(findAll());
        all.removeIf(x -> x.id.equals(id));
        store.writeList(FILE, all);
    }

    public void deleteByProject(String projectId) {
        List<Membership> all = new ArrayList<>(findAll());
        all.removeIf(x -> x.projectId.equals(projectId));
        store.writeList(FILE, all);
    }

    public void deleteByProjectUser(String projectId, String userId) {
        List<Membership> all = new ArrayList<>(findAll());
        all.removeIf(x -> x.projectId.equals(projectId) && x.userId.equals(userId));
        store.writeList(FILE, all);
    }
}
