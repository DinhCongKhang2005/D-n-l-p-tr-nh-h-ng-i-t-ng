package com.example.duanquanly.repository;

import com.example.duanquanly.model.User;
import com.fasterxml.jackson.core.type.TypeReference;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserRepository {
    private static final String FILE = "users.json";
    private final JsonStore store;

    public UserRepository(JsonStore store) {
        this.store = store;
    }

    public List<User> findAll() {
        return store.readList(FILE, new TypeReference<List<User>>() {});
    }

    public Optional<User> findById(String id) {
        return findAll().stream().filter(u -> u.id.equals(id)).findFirst();
    }

    public Optional<User> findByUsername(String username) {
        return findAll().stream().filter(u -> u.username.equalsIgnoreCase(username)).findFirst();
    }

    public void save(User u) {
        List<User> all = new ArrayList<>(findAll());
        all.removeIf(x -> x.id.equals(u.id));
        all.add(u);
        store.writeList(FILE, all);
    }

    public void delete(String id) {
        List<User> all = new ArrayList<>(findAll());
        all.removeIf(x -> x.id.equals(id));
        store.writeList(FILE, all);
    }
}
