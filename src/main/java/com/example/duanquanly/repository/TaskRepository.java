package com.example.duanquanly.repository;

import com.example.duanquanly.model.Task;
import com.fasterxml.jackson.core.type.TypeReference;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class TaskRepository {
    private static final String FILE = "tasks.json";
    private final JsonStore store;

    public TaskRepository(JsonStore store) {
        this.store = store;
    }

    public List<Task> findAll() {
        return store.readList(FILE, new TypeReference<List<Task>>() {});
    }

    public Optional<Task> findById(String id) {
        return findAll().stream().filter(t -> t.id.equals(id)).findFirst();
    }

    public List<Task> findByProjectId(String projectId) {
        return findAll().stream().filter(t -> t.projectId.equals(projectId)).collect(Collectors.toList());
    }

    public void save(Task t) {
        List<Task> all = new ArrayList<>(findAll());
        all.removeIf(x -> x.id.equals(t.id));
        all.add(t);
        store.writeList(FILE, all);
    }

    public void delete(String id) {
        List<Task> all = new ArrayList<>(findAll());
        all.removeIf(x -> x.id.equals(id));
        store.writeList(FILE, all);
    }

    public void deleteByProject(String projectId) {
        List<Task> all = new ArrayList<>(findAll());
        all.removeIf(x -> x.projectId.equals(projectId));
        store.writeList(FILE, all);
    }
}
