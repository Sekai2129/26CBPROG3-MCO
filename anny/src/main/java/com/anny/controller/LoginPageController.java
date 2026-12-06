package com.anny.controller;

import com.anny.App;
import com.anny.model.StudentModel;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.io.IOException;

public class LoginPageController {

    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label messageLabel;

    @FXML
    private void login() {

        String result = App.getLoginController().login(
                emailField.getText(),
                passwordField.getText()
        );

        if (result != null) {
            messageLabel.setText(result);
            return;
        }

        StudentModel student = App.getLoginController().getCurrentStudent();

        App.setSelectedProgram(student.getProgram());

        try {
            App.showPage("flowchart.fxml");
        } catch (IOException e) {
            e.printStackTrace();
            messageLabel.setText("Unable to open your flowchart.");
        }
    }

    @FXML
    private void openRegister() {
        try {
            App.showPage("register.fxml");
        } catch (IOException e) {
            e.printStackTrace();
            messageLabel.setText("Unable to open registration.");
        }
    }
}
