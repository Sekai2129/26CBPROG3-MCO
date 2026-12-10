package com.anny.controller;

import com.anny.App;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;

import java.io.IOException;

public class ChangePasswordPageController {

    @FXML private PasswordField currentPasswordField;
    @FXML private PasswordField newPasswordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Label messageLabel;

    @FXML
    private void changePassword() {

        String currentPassword = currentPasswordField.getText();
        String newPassword = newPasswordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        if (!newPassword.equals(confirmPassword)) {
            messageLabel.setText("New passwords do not match.");
            return;
        }

        String result = App.getLoginController().changePassword(
                currentPassword,
                newPassword
        );

        if (result != null) {
            messageLabel.setText(result);
            return;
        }

        currentPasswordField.clear();
        newPasswordField.clear();
        confirmPasswordField.clear();

        messageLabel.setStyle("-fx-text-fill: #176b45;");
        messageLabel.setText("Password successfully changed.");
    }

    @FXML
    private void backToHome() {
        try {
            App.showPage("home.fxml");
        } catch (IOException e) {
            e.printStackTrace();
            messageLabel.setText("Unable to return to home.");
        }
    }
}
