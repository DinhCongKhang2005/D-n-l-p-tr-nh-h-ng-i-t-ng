package com.example.duanquanly;

import com.example.duanquanly.core.Session;
import com.example.duanquanly.repository.*;
import com.example.duanquanly.service.*;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.nio.file.Files;
import java.nio.file.Path;

public class MainApp extends Application {

    public static Stage PRIMARY_STAGE;

    public static AuthService authService;
    public static ProjectService projectService;
    public static TaskService taskService;
    public static MemberService memberService;
    public static ReportService reportService;

    @Override
    public void start(Stage stage) throws Exception {
        PRIMARY_STAGE = stage;

        ensureDataFolder();

        JsonStore store = new JsonStore("data");

        UserRepository userRepo = new UserRepository(store);
        ProjectRepository projectRepo = new ProjectRepository(store);
        TaskRepository taskRepo = new TaskRepository(store);
        MembershipRepository membershipRepo = new MembershipRepository(store);

        authService = new AuthService(userRepo);
        projectService = new ProjectService(projectRepo, membershipRepo);
        taskService = new TaskService(taskRepo, projectRepo);
        memberService = new MemberService(userRepo, membershipRepo, projectRepo);
        reportService = new ReportService(projectRepo, taskRepo, membershipRepo, userRepo);

        SampleDataSeeder.seedIfEmpty(userRepo, projectRepo, taskRepo, membershipRepo);

        goLogin();
    }

    public static void goLogin() {
        try {
            Session.clearAll();
            FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("/com/example/duanquanly/fxml/login.fxml"));
            Scene scene = new Scene(loader.load(), 1180, 720);
            attachStyles(scene);
            PRIMARY_STAGE.setTitle("Project Manager");
            PRIMARY_STAGE.setScene(scene);
            PRIMARY_STAGE.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void goShell() {
        try {
            FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("/com/example/duanquanly/fxml/shell.fxml"));
            Scene scene = new Scene(loader.load(), 1280, 760);
            attachStyles(scene);
            PRIMARY_STAGE.setTitle("Project Manager");
            PRIMARY_STAGE.setScene(scene);
            PRIMARY_STAGE.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void attachStyles(Scene scene) {
        scene.getStylesheets().add(MainApp.class.getResource("/styles/tokens.css").toExternalForm());
        scene.getStylesheets().add(MainApp.class.getResource("/styles/linear.css").toExternalForm());
    }

    private void ensureDataFolder() {
        try {
            Path p = Path.of("data");
            if (!Files.exists(p)) Files.createDirectories(p);
        } catch (Exception ignored) {}
    }
}
