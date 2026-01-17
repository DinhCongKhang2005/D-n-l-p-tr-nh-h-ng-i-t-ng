package com.example.duanquanly.repository;

import com.example.duanquanly.util.Json;
import com.fasterxml.jackson.core.type.TypeReference;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class JsonStore {
    private final String baseDir;

    public JsonStore(String baseDir) {
        this.baseDir = baseDir;
    }

    public <T> List<T> readList(String filename, TypeReference<List<T>> ref) {
        try {
            File f = Path.of(baseDir, filename).toFile();
            if (!f.exists() || f.length() == 0) return new ArrayList<>();
            return Json.mapper().readValue(f, ref);
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    public <T> void writeList(String filename, List<T> data) {
        try {
            Path p = Path.of(baseDir, filename);
            if (!Files.exists(p.getParent())) Files.createDirectories(p.getParent());
            Json.mapper().writeValue(p.toFile(), data);
        } catch (Exception e) {
            throw new RuntimeException("Cannot write " + filename + ": " + e.getMessage(), e);
        }
    }
}
