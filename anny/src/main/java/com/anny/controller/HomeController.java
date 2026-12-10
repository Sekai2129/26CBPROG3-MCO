package com.anny.controller;

import com.anny.App;
import com.anny.model.ProgramModel;
import com.anny.model.StudentModel;

import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.util.StringConverter;

import java.io.IOException;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

public class HomeController {

    @FXML
    private ComboBox<ProgramModel> programComboBox;

    @FXML
    private Label messageLabel;

    @FXML
    public void initialize() {

        // Get programs from the shared database
        programComboBox.getItems().addAll(
            App.getDatabase().getAllPrograms()
        );

        // Display the program name and code in the dropdown
        programComboBox.setConverter(new StringConverter<ProgramModel>() {

            @Override
            public String toString(ProgramModel program) {
                if (program == null) {
                    return "";
                }

                return program.getProgramName()
                    + " (" + program.getProgramCode() + ")";
            }

            @Override
            public ProgramModel fromString(String string) {
                return null;
            }
        });
    }

    @FXML
    private void openFlowchart() {

        ProgramModel selected = programComboBox.getValue();

        if (selected == null) {
            messageLabel.setText("Please select a program first.");
            return;
        }

        App.setSelectedProgram(selected);

        try {
            App.showPage("flowchart.fxml");
        } catch (IOException e) {
            e.printStackTrace();
            messageLabel.setText("Unable to open the flowchart.");
        }
    }

    @FXML
    private void signOut() {
        App.getLoginController().logout();
        App.setSelectedProgram(null);

        try {
            App.showPage("login.fxml");
        } catch (IOException e) {
            e.printStackTrace();
            messageLabel.setText("Unable to return to the login page.");
        }
    }

    @FXML
    private void openChangePassword() {
        try {
            App.showPage("change-password.fxml");
        } catch (IOException e) {
            e.printStackTrace();
            messageLabel.setText("Unable to open the change password page.");
        }
    }

    @FXML
    private void deleteAccount() {

        StudentModel student = App.getLoginController().getCurrentStudent();

        if (student == null) {
            return;
        }

        boolean hasPlan = App.getStudentController()
                .hasPlan(student.getStudentID());

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);

        confirmation.setTitle("Delete Account");
        confirmation.setHeaderText("Are you sure you want to delete your account?");

        if (hasPlan) {
            confirmation.setContentText(
                    "Your account and its associated flowchart plan will also be deleted. "
                    + "This action cannot be undone."
            );
        } else {
            confirmation.setContentText(
                    "Your account will be permanently deleted. This action cannot be undone."
            );
        }

        ButtonType deleteButton = new ButtonType("Delete Account");
        ButtonType cancelButton = ButtonType.CANCEL;

        confirmation.getButtonTypes().setAll(deleteButton, cancelButton);

        confirmation.showAndWait().ifPresent(response -> {

            if (response == deleteButton) {

                String result = App.getStudentController().deleteStudent(
                        student.getStudentID(),
                        true
                );

                if (result != null) {
                    Alert error = new Alert(Alert.AlertType.ERROR);
                    error.setTitle("Account Deletion Failed");
                    error.setHeaderText("Your account could not be deleted.");
                    error.setContentText(result);
                    error.showAndWait();
                    return;
                }

                App.getLoginController().logout();
                App.setSelectedProgram(null);

                try {
                    App.showPage("login.fxml");
                } catch (java.io.IOException e) {
                    e.printStackTrace();
                }
            }
        });
    }

}
