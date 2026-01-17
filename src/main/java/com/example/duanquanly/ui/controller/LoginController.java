package com.example.duanquanly.ui.controller;

import com.example.duanquanly.MainApp;
import com.example.duanquanly.core.Session;
import com.example.duanquanly.core.Result;
import com.example.duanquanly.model.User;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController {

    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private Label lblError;

    @FXML
    public void initialize() {
        lblError.setText("");
        txtUsername.setText("manager");
        txtPassword.setText("123");
    }

    @FXML
    private void onClear() {
        txtUsername.clear();
        txtPassword.clear();
        lblError.setText("");
    }

    @FXML
    private void onLogin() {
        String u = txtUsername.getText() == null ? "" : txtUsername.getText().trim();
        String p = txtPassword.getText() == null ? "" : txtPassword.getText().trim();

        Result<User> r = MainApp.authService.login(u, p);
        if (!r.ok) {
            lblError.setText("❌ " + r.message);
            return;
        }

        Session.setUser(r.data);
        MainApp.goShell();
    }
}
