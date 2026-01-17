package com.example.duanquanly;

import com.example.duanquanly.model.*;
import com.example.duanquanly.model.enums.Role;
import com.example.duanquanly.model.enums.TaskStatus;
import com.example.duanquanly.repository.*;

import java.time.LocalDate;

public class SampleDataSeeder {

    public static void seedIfEmpty(UserRepository userRepo,
                                   ProjectRepository projectRepo,
                                   TaskRepository taskRepo,
                                   MembershipRepository membershipRepo) {

        if (!userRepo.findAll().isEmpty()) return;

        User manager = new User("U1", "manager", "123", Role.MANAGER, "Project Manager");
        User dev1 = new User("U2", "dev1", "123", Role.MEMBER, "Developer");
        User dev2 = new User("U3", "dev2", "123", Role.MEMBER, "Developer");

        userRepo.save(manager);
        userRepo.save(dev1);
        userRepo.save(dev2);

        Project p1 = new Project("P1", "App Quản Lý Dự Án", "Demo Linear UI", LocalDate.now().minusDays(5));
        Project p2 = new Project("P2", "Website Landing", "Landing + tracking", LocalDate.now().minusDays(12));
        projectRepo.save(p1);
        projectRepo.save(p2);

        membershipRepo.save(new Membership("M1", "P1", "U1"));
        membershipRepo.save(new Membership("M2", "P1", "U2"));
        membershipRepo.save(new Membership("M3", "P1", "U3"));
        membershipRepo.save(new Membership("M4", "P2", "U1"));
        membershipRepo.save(new Membership("M5", "P2", "U2"));

        taskRepo.save(new Task("T1", "P1", "Login + Shell", "Layout menu trái + router", "U2",
                TaskStatus.IN_PROGRESS, LocalDate.now().plusDays(3)));
        taskRepo.save(new Task("T2", "P1", "CRUD Project", "Thêm/sửa/xóa project", "U3",
                TaskStatus.TODO, LocalDate.now().plusDays(6)));
        taskRepo.save(new Task("T3", "P1", "Dashboard", "Tiến độ + thống kê", "U2",
                TaskStatus.TODO, LocalDate.now().plusDays(8)));

        taskRepo.save(new Task("T4", "P2", "Design Landing", "UI/UX + responsive", "U2",
                TaskStatus.DONE, LocalDate.now().minusDays(1)));
        taskRepo.save(new Task("T5", "P2", "Tracking Events", "GA + event tracking", "U1",
                TaskStatus.IN_PROGRESS, LocalDate.now().plusDays(2)));
    }
}
