package com.example.duanquanly.core;

public class Validation {
    public static String notBlank(String s, String msg) {
        if (s == null || s.trim().isEmpty()) return msg;
        return null;
    }
}
