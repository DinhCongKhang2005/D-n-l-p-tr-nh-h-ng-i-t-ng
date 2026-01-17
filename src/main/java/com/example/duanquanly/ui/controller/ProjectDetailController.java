package com.example.duanquanly.ui.controller;

import com.example.duanquanly.MainApp;
import com.example.duanquanly.core.Session;
import com.example.duanquanly.core.Ids;
import com.example.duanquanly.model.Project;
import com.example.duanquanly.model.Task;
import com.example.duanquanly.model.User;
import com.example.duanquanly.model.enums.TaskStatus;
import com.example.duanquanly.util.Dates;
import com.example.duanquanly.util.FxDialogs;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;
import javafx.scene.control.ButtonType;

import java.time.LocalDate;
import java.util.List;

public class ProjectDetailController {

    @FXML private Label lblProjectName;
    @FXML private Label lblProjectDesc;

    @FXML private ProgressBar progress;
    @FXML private Label lblProgress;
    @FXML private Label lblOverdue;

    @FXML private ListView<User> lvMembers;

    @FXML private TableView<Task> tblTasks;
    @FXML private TableColumn<Task, String> colId;
    @FXML private TableColumn<Task, String> colTitle;
    @FXML private TableColumn<Task, String> colStatus;
    @FXML private TableColumn<Task, String> colAssignee;
    @FXML private TableColumn<Task, String> colDue;
    @FXML private TableColumn<Task, String> colDesc;

    private String projectId;
    private Project project;

    @FXML
    public void initialize() {
        projectId = Session.getCurrentProjectId();
        project = MainApp.projectService.get(projectId);
        if (project == null) {
            FxDialogs.error("Không tìm thấy project");
            return;
        }

        lblProjectName.setText(project.name);
        lblProjectDesc.setText(project.description == null ? "" : project.description);

        colId.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().id));
        colTitle.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().title));
        colStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().status.name()));
        colAssignee.setCellValueFactory(c -> {
            String uid = c.getValue().assigneeUserId;
            if (uid == null || uid.isBlank()) return new SimpleStringProperty("-");
            User u = MainApp.memberService.getUser(uid);
            return new SimpleStringProperty(u == null ? "-" : u.username);
        });
        colDue.setCellValueFactory(c -> new SimpleStringProperty(Dates.fmt(c.getValue().dueDate)));
        colDesc.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().description));

        reloadAll();
    }

    private void reloadAll() {
        reloadMembers();
        reloadTasks();
        refreshProgress();
    }

    private void reloadMembers() {
        List<User> members = MainApp.memberService.membersOfProject(projectId);
        lvMembers.setItems(FXCollections.observableArrayList(members));
    }

    private void reloadTasks() {
        List<Task> tasks = MainApp.taskService.listByProject(projectId);
        tblTasks.setItems(FXCollections.observableArrayList(tasks));
    }

    private void refreshProgress() {
        double ratio = MainApp.reportService.progressRatio(projectId);
        progress.setProgress(ratio);
        lblProgress.setText((int)Math.round(ratio * 100) + "%");

        int overdue = MainApp.reportService.overdueCount(projectId);
        lblOverdue.setText("Overdue: " + overdue);
    }

    // ---------------- Members ----------------

    @FXML
    private void onAddMember() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/duanquanly/fxml/dialogs/member_picker_dialog.fxml"));
            DialogPane pane = loader.load();

            MemberPickerDialogController ctl = loader.getController();
            ctl.setProjectId(projectId);

            Dialog<ButtonType> dialog = new Dialog<>();
            dialog.setTitle("Add Member");
            dialog.setDialogPane(pane);
            dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

            Button ok = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
            ok.getStyleClass().add("btnPrimary");

            var res = dialog.showAndWait();
            if (res.isEmpty() || res.get() != ButtonType.OK) return;

            User picked = ctl.getPickedUser();
            if (picked == null) {
                FxDialogs.info("Bạn chưa chọn member");
                return;
            }

            MainApp.projectService.addMember(projectId, picked.id);
            reloadMembers();

        } catch (Exception e) {
            e.printStackTrace();
            FxDialogs.error("Không mở được member picker");
        }
    }

    @FXML
    private void onRemoveMember() {
        User u = lvMembers.getSelectionModel().getSelectedItem();
        if (u == null) {
            FxDialogs.info("Chọn member để remove");
            return;
        }
        if (!FxDialogs.confirm("Remove " + u.username + " khỏi project?")) return;

        MainApp.projectService.removeMember(projectId, u.id);
        reloadMembers();
    }

    // ---------------- Tasks ----------------

    @FXML
    private void onNewTask() {
        TaskDialogController.ResultTask data = openTaskDialog(null);
        if (data == null) return;

        MainApp.taskService.create(projectId, data.title, data.desc, data.assigneeId, data.status, data.dueDate);
        reloadTasks();
        refreshProgress();
    }

    @FXML
    private void onEditTask() {
        Task t = tblTasks.getSelectionModel().getSelectedItem();
        if (t == null) {
            FxDialogs.info("Chọn task để sửa");
            return;
        }

        TaskDialogController.ResultTask data = openTaskDialog(t);
        if (data == null) return;

        t.title = data.title;
        t.description = data.desc;
        t.assigneeUserId = data.assigneeId;
        t.status = data.status;
        t.dueDate = data.dueDate;

        MainApp.taskService.update(t);
        reloadTasks();
        refreshProgress();
    }

    @FXML
    private void onDeleteTask() {
        Task t = tblTasks.getSelectionModel().getSelectedItem();
        if (t == null) {
            FxDialogs.info("Chọn task để xoá");
            return;
        }

        if (!FxDialogs.confirm("Xoá task: " + t.title + " ?")) return;

        MainApp.taskService.delete(t.id);
        reloadTasks();
        refreshProgress();
    }

    private TaskDialogController.ResultTask openTaskDialog(Task t) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/duanquanly/fxml/dialogs/task_dialog.fxml"));
            DialogPane pane = loader.load();

            TaskDialogController ctl = loader.getController();
            ctl.setProjectId(projectId);
            ctl.setEditing(t);

            Dialog<ButtonType> dialog = new Dialog<>();
            dialog.setTitle(t == null ? "New Task" : "Edit Task");
            dialog.setDialogPane(pane);
            dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

            Button ok = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
            ok.getStyleClass().add("btnPrimary");

            var res = dialog.showAndWait();
            if (res.isEmpty() || res.get() != ButtonType.OK) return null;

            return ctl.getResult();

        } catch (Exception e) {
            e.printStackTrace();
            FxDialogs.error("Không mở dialog Task");
            return null;
        }
    }
}
