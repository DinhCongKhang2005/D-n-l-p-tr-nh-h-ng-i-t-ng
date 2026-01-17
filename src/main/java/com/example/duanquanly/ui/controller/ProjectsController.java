package com.example.duanquanly.ui.controller;

import com.example.duanquanly.MainApp;
import com.example.duanquanly.core.Session;
import com.example.duanquanly.model.Project;
import com.example.duanquanly.util.FxDialogs;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.time.format.DateTimeFormatter;

public class ProjectsController {

    @FXML private TableView<Project> tblProjects;
    @FXML private TableColumn<Project, String> colId;
    @FXML private TableColumn<Project, String> colName;
    @FXML private TableColumn<Project, String> colStart;
    @FXML private TableColumn<Project, String> colDesc;

    private final DateTimeFormatter F = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @FXML
    public void initialize() {
        colId.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().id));
        colName.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().name));
        colStart.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().startDate == null ? "" : F.format(c.getValue().startDate)
        ));
        colDesc.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().description));

        refresh();
    }

    private void refresh() {
        tblProjects.setItems(FXCollections.observableArrayList(MainApp.projectService.listProjects()));
    }

    @FXML
    private void onNewProject() {
        ProjectDialogController.ResultData data = openProjectDialog(null);
        if (data == null) return;

        MainApp.projectService.create(data.name, data.desc, data.startDate);
        refresh();
    }

    @FXML
    private void onEditProject() {
        Project p = tblProjects.getSelectionModel().getSelectedItem();
        if (p == null) {
            FxDialogs.info("Chọn project để sửa");
            return;
        }

        ProjectDialogController.ResultData data = openProjectDialog(p);
        if (data == null) return;

        p.name = data.name;
        p.description = data.desc;
        p.startDate = data.startDate;

        MainApp.projectService.update(p);
        refresh();
    }

    @FXML
    private void onDeleteProject() {
        Project p = tblProjects.getSelectionModel().getSelectedItem();
        if (p == null) {
            FxDialogs.info("Chọn project để xoá");
            return;
        }

        if (!FxDialogs.confirm("Xoá project: " + p.name + " ?")) return;

        // xóa project sẽ xóa membership (task sẽ vẫn còn - có thể mở rộng sau)
        MainApp.projectService.delete(p.id);
        refresh();
    }

    @FXML
    private void onOpenDetail() {
        Project p = tblProjects.getSelectionModel().getSelectedItem();
        if (p == null) {
            FxDialogs.info("Chọn project để mở detail");
            return;
        }

        Session.setCurrentProjectId(p.id);

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/duanquanly/fxml/pages/project_detail.fxml"));
            Scene scene = new Scene(loader.load(), 1100, 720);
            scene.getStylesheets().add(MainApp.class.getResource("/styles/tokens.css").toExternalForm());
            scene.getStylesheets().add(MainApp.class.getResource("/styles/linear.css").toExternalForm());

            Stage st = new Stage();
            st.setTitle("Project Detail - " + p.name);
            st.initModality(Modality.APPLICATION_MODAL);
            st.setScene(scene);
            st.showAndWait();

            refresh();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private ProjectDialogController.ResultData openProjectDialog(Project p) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/duanquanly/fxml/dialogs/project_dialog.fxml"));
            DialogPane pane = loader.load();

            ProjectDialogController ctl = loader.getController();
            ctl.setEditing(p);

            Dialog<ButtonType> dialog = new Dialog<>();
            dialog.setTitle(p == null ? "New Project" : "Edit Project");
            dialog.setDialogPane(pane);
            dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

            Button ok = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
            ok.getStyleClass().add("btnPrimary");

            dialog.setResultConverter(btn -> btn);
            var res = dialog.showAndWait();
            if (res.isEmpty() || res.get() != ButtonType.OK) return null;

            return ctl.getResult();
        } catch (Exception e) {
            e.printStackTrace();
            FxDialogs.error("Không mở dialog Project");
            return null;
        }
    }
}
