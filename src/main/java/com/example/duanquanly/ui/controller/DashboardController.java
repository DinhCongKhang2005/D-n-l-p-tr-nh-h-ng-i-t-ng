package com.example.duanquanly.ui.controller;

import com.example.duanquanly.MainApp;
import com.example.duanquanly.model.Project;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.format.DateTimeFormatter;
import java.util.Map;

public class DashboardController {

    @FXML private Label lblTotalProjects;
    @FXML private Label lblTotalTasks;
    @FXML private Label lblOverdue;

    @FXML private ComboBox<Project> cbProjects;
    @FXML private ProgressBar progress;
    @FXML private Label lblProgress;

    @FXML private Label lblTodo;
    @FXML private Label lblInProgress;
    @FXML private Label lblDone;

    @FXML private TableView<Project> tblProjects;
    @FXML private TableColumn<Project, String> colId;
    @FXML private TableColumn<Project, String> colName;
    @FXML private TableColumn<Project, String> colStart;
    @FXML private TableColumn<Project, String> colProgress;

    private final DateTimeFormatter F = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @FXML
    public void initialize() {
        colId.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().id));
        colName.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().name));
        colStart.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().startDate == null ? "" : F.format(c.getValue().startDate)
        ));
        colProgress.setCellValueFactory(c -> {
            double pr = MainApp.reportService.progressRatio(c.getValue().id);
            return new SimpleStringProperty((int)Math.round(pr * 100) + "%");
        });

        loadData();
    }

    private void loadData() {
        var projects = MainApp.reportService.allProjects();
        tblProjects.setItems(FXCollections.observableArrayList(projects));
        cbProjects.setItems(FXCollections.observableArrayList(projects));

        int totalProjects = projects.size();
        int totalTasks = projects.stream()
                .mapToInt(p -> MainApp.reportService.tasks(p.id).size())
                .sum();
        int overdue = projects.stream()
                .mapToInt(p -> MainApp.reportService.overdueCount(p.id))
                .sum();

        lblTotalProjects.setText(String.valueOf(totalProjects));
        lblTotalTasks.setText(String.valueOf(totalTasks));
        lblOverdue.setText(String.valueOf(overdue));

        if (!projects.isEmpty()) {
            cbProjects.getSelectionModel().select(0);
            refreshProjectStats(projects.get(0));
        }
    }

    @FXML
    private void onChooseProject() {
        Project p = cbProjects.getSelectionModel().getSelectedItem();
        if (p != null) refreshProjectStats(p);
    }

    private void refreshProjectStats(Project p) {
        double ratio = MainApp.reportService.progressRatio(p.id);
        progress.setProgress(ratio);
        lblProgress.setText((int)Math.round(ratio * 100) + "%");

        Map<String, Integer> m = MainApp.reportService.taskCountByStatus(p.id);
        lblTodo.setText(String.valueOf(m.getOrDefault("TODO", 0)));
        lblInProgress.setText(String.valueOf(m.getOrDefault("IN_PROGRESS", 0)));
        lblDone.setText(String.valueOf(m.getOrDefault("DONE", 0)));
    }
}
