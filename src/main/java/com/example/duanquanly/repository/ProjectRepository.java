package com.example.duanquanly.repository;

import com.example.duanquanly.model.Project;
import com.fasterxml.jackson.core.type.TypeReference;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProjectRepository {
    private static final String FILE = "projects.json";
    private final JsonStore store;

    public ProjectRepository(JsonStore store) {
        this.store = store;
    }

    public List<Project> findAll() {
        return store.readList(FILE, new TypeReference<List<Project>>() {});
    }

    public Optional<Project> findById(String id) {
        return findAll().stream().filter(p -> p.id.equals(id)).findFirst();
    }

    public void save(Project p) {
        List<Project> all = new ArrayList<>(findAll());
        all.removeIf(x -> x.id.equals(p.id));
        all.add(p);
        store.writeList(FILE, all);
    }

    public void delete(String id) {
        List<Project> all = new ArrayList<>(findAll());
        all.removeIf(x -> x.id.equals(id));
        store.writeList(FILE, all);
    }
}
