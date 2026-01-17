package com.example.duanquanly.ui.controller;

import com.example.duanquanly.MainApp;
import com.example.duanquanly.model.Task;
import com.example.duanquanly.model.User;
import com.example.duanquanly.model.enums.TaskStatus;
import com.example.duanquanly.util.Dates;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.time.LocalDate;
import java.util.List;

public class TaskDialogController {

    @FXML private TextField txtTitle;
    @FXML private TextArea txtDesc;
    @FXML private ComboBox<TaskStatus> cbStatus;
    @FXML private ComboBox<User> cbAssignee;
    @FXML private TextField txtDue;
    @FXML private Label lblErr;

    private String projectId;
    private Task editing;

    public static class ResultTask {
        public String title;
        public String desc;
        public TaskStatus status;
        public String assigneeId;
        public LocalDate dueDate;
    }

    @FXML
    public void initialize() {
        lblErr.setText("");
        cbStatus.setItems(FXCollections.observableArrayList(TaskStatus.values()));
        cbStatus.getSelectionModel().select(TaskStatus.TODO);
    }

    public void setProjectId(String projectId) {
        this.projectId = projectId;
        List<User> members = MainApp.memberService.membersOfProject(projectId);
        cbAssignee.setItems(FXCollections.observableArrayList(members));
        if (!members.isEmpty()) cbAssignee.getSelectionModel().select(0);
    }

    public void setEditing(Task t) {
        this.editing = t;
        if (t == null) return;

        txtTitle.setText(t.title);
        txtDesc.setText(t.description);
        cbStatus.getSelectionModel().select(t.status);
        txtDue.setText(Dates.fmt(t.dueDate));

        if (t.assigneeUserId != null) {
            for (User u : cbAssignee.getItems()) {
                if (u.id.equals(t.assigneeUserId)) {
                    cbAssignee.getSelectionModel().select(u);
                    break;
                }
            }
        }
    }

    public ResultTask getResult() {
        ResultTask r = new ResultTask();
        r.title = safe(txtTitle.getText());
        r.desc = safe(txtDesc.getText());
        r.status = cbStatus.getSelectionModel().getSelectedItem();
        User u = cbAssignee.getSelectionModel().getSelectedItem();
        r.assigneeId = u == null ? null : u.id;
        r.dueDate = Dates.parse(safe(txtDue.getText()));
        return r;
    }

    private String safe(String s) {
        return s == null ? "" : s.trim();
    }
}
