package com.example.duanquanly.ui.controller;

import com.example.duanquanly.MainApp;
import com.example.duanquanly.model.User;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MemberPickerDialogController {

    @FXML private ListView<User> lvUsers;
    @FXML private Label lblHint;

    private String projectId;

    @FXML
    public void initialize() {
        lblHint.setText("Chọn 1 user rồi bấm OK");
    }

    public void setProjectId(String projectId) {
        this.projectId = projectId;
        loadUsers();
    }

    private void loadUsers() {
        List<User> all = MainApp.memberService.listUsers();
        Set<String> existed = new HashSet<>(
                MainApp.memberService.membersOfProject(projectId).stream().map(u -> u.id).toList()
        );

        List<User> canAdd = all.stream().filter(u -> !existed.contains(u.id)).toList();
        lvUsers.setItems(FXCollections.observableArrayList(canAdd));
        if (!canAdd.isEmpty()) lvUsers.getSelectionModel().select(0);
    }

    public User getPickedUser() {
        return lvUsers.getSelectionModel().getSelectedItem();
    }
}
