package com.example.duanquanly.ui.controller;

import com.example.duanquanly.model.Project;
import com.example.duanquanly.util.Dates;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.time.LocalDate;

public class ProjectDialogController {

    @FXML private TextField txtName;
    @FXML private TextArea txtDesc;
    @FXML private TextField txtStart;
    @FXML private Label lblErr;

    private Project editing;

    public static class ResultData {
        public String name;
        public String desc;
        public LocalDate startDate;
    }

    @FXML
    public void initialize() {
        lblErr.setText("");
    }

    public void setEditing(Project p) {
        this.editing = p;
        if (p == null) return;

        txtName.setText(p.name);
        txtDesc.setText(p.description);
        txtStart.setText(Dates.fmt(p.startDate));
    }

    public ResultData getResult() {
        ResultData d = new ResultData();
        d.name = safe(txtName.getText());
        d.desc = safe(txtDesc.getText());
        d.startDate = Dates.parse(safe(txtStart.getText()));
        return d;
    }

    private String safe(String s) {
        return s == null ? "" : s.trim();
    }
}
