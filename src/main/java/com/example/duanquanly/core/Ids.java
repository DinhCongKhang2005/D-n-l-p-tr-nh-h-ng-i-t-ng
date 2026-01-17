package com.example.duanquanly.core;

import java.util.UUID;

public class Ids {
    public static String shortId(String prefix) {
        return prefix + "_" + UUID.randomUUID().toString().substring(0, 8);
    }
}
