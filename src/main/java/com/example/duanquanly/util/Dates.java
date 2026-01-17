package com.example.duanquanly.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Dates {
    private static final DateTimeFormatter F = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public static String fmt(LocalDate d) {
        return d == null ? "" : F.format(d);
    }

    public static LocalDate parse(String s) {
        if (s == null || s.trim().isEmpty()) return null;
        return LocalDate.parse(s.trim(), F);
    }
}
