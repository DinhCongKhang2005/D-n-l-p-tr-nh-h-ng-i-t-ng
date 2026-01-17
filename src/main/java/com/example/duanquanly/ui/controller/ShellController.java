package com.example.duanquanly.ui.controller;

import com.example.duanquanly.MainApp;
import com.example.duanquanly.core.Session;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

public class ShellController {

    @FXML private StackPane contentRoot;

    @FXML private Label lblUser;
    @FXML private Label lblTitle;
    @FXML private Label lblHint;

    @FXML private Button btnProjects;
    @FXML private Button btnDashboard;
    @FXML private Button btnMembers;

    @FXML
    public void initialize() {
        var u = Session.getUser();
        if (u != null) {
            lblUser.setText("@" + u.username + " • " + u.role);
        }
        goDashboard(); // default
    }

    @FXML
    private void onLogout() {
        MainApp.goLogin();
    }

    @FXML
    private void goProjects() {
        setActive(btnProjects);
        lblTitle.setText("Projects");
        lblHint.setText("Manage projects (add/edit/delete)");
        loadPage("/com/example/duanquanly/fxml/pages/projects.fxml");
    }

    @FXML
    private void goDashboard() {
        setActive(btnDashboard);
        lblTitle.setText("Dashboard");
        lblHint.setText("Progress overview");
        loadPage("/com/example/duanquanly/fxml/pages/dashboard.fxml");
    }

    @FXML
    private void goMembers() {
        setActive(btnMembers);
        lblTitle.setText("Members");
        lblHint.setText("Member workload & assignments");
        loadPage("/com/example/duanquanly/fxml/pages/members.fxml");
    }

    private void loadPage(String fxml) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxml));
            contentRoot.getChildren().setAll(new javafx.scene.Node[]{ loader.load() });

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void setActive(Button active) {
        btnProjects.getStyleClass().remove("navBtnActive");
        btnDashboard.getStyleClass().remove("navBtnActive");
        btnMembers.getStyleClass().remove("navBtnActive");

        active.getStyleClass().add("navBtnActive");
    }
}
