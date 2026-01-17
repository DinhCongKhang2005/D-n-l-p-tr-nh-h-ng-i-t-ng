package com.example.duanquanly.ui.controller;

import com.example.duanquanly.MainApp;
import com.example.duanquanly.model.Project;
import com.example.duanquanly.model.User;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class MembersController {

    @FXML private TableView<User> tblMembers;

    @FXML private TableColumn<User, String> colUser;
    @FXML private TableColumn<User, String> colRole;
    @FXML private TableColumn<User, String> colPos;
    @FXML private TableColumn<User, String> colCount;
    @FXML private TableColumn<User, String> colProjects;

    @FXML
    public void initialize() {
        colUser.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().username));
        colRole.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().role.name()));
        colPos.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().position));
        load();
    }

    private void load() {
        Map<String, List<Project>> map = MainApp.memberService.projectMapByUser();
        List<User> users = MainApp.memberService.listUsers();

        colCount.setCellValueFactory(c -> {
            List<Project> ps = map.getOrDefault(c.getValue().id, List.of());
            return new SimpleStringProperty(String.valueOf(ps.size()));
        });

        colProjects.setCellValueFactory(c -> {
            List<Project> ps = map.getOrDefault(c.getValue().id, List.of());
            String names = ps.stream().map(p -> p.name).collect(Collectors.joining(", "));
            return new SimpleStringProperty(names);
        });

        tblMembers.setItems(FXCollections.observableArrayList(users));
    }
}
