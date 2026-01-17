package com.example.duanquanly.service;

import com.example.duanquanly.core.Result;
import com.example.duanquanly.model.User;
import com.example.duanquanly.repository.UserRepository;

public class AuthService {
    private final UserRepository userRepo;

    public AuthService(UserRepository userRepo) {
        this.userRepo = userRepo;
    }

    public Result<User> login(String username, String password) {
        var uOpt = userRepo.findByUsername(username);
        if (uOpt.isEmpty()) return Result.fail("User không tồn tại");
        User u = uOpt.get();
        if (!u.password.equals(password)) return Result.fail("Sai mật khẩu");
        return Result.ok(u);
    }
}
