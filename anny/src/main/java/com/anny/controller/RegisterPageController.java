package com.anny.controller;

import com.anny.App;
import com.anny.model.ProgramModel;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;

import java.io.IOException;

public class RegisterPageController {

    @FXML private TextField nameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private TextField universityIDField;

    @FXML private ComboBox<ProgramModel> programComboBox;
    @FXML private ComboBox<String> studentTypeComboBox;
    @FXML private ComboBox<ProgramModel> previousProgramComboBox;

    @FXML private Label messageLabel;

    @FXML
    public void initialize() {

        programComboBox.setItems(
                FXCollections.observableArrayList(
                        App.getDatabase().getAllPrograms()
                )
        );

        previousProgramComboBox.setItems(
                FXCollections.observableArrayList(
                        App.getDatabase().getAllPrograms()
                )
        );

        StringConverter<ProgramModel> programConverter =
                new StringConverter<>() {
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
                };

        programComboBox.setConverter(programConverter);
        previousProgramComboBox.setConverter(programConverter);

        studentTypeComboBox.setItems(
                FXCollections.observableArrayList(
                        "Normal", "Irregular", "Shiftee"
                )
        );

        studentTypeComboBox.setOnAction(
                event -> updateStudentTypeFields()
        );

        studentTypeComboBox.getSelectionModel().selectFirst();
        updateStudentTypeFields();
    }

    private void updateStudentTypeFields() {

        String type = studentTypeComboBox.getValue();

        previousProgramComboBox.setVisible("Shiftee".equals(type));
        previousProgramComboBox.setManaged("Shiftee".equals(type));
    }

    @FXML
    private void register() {

        String name = nameField.getText();
        String email = emailField.getText();
        String password = passwordField.getText();
        String universityID = universityIDField.getText();

        ProgramModel program = programComboBox.getValue();
        String type = studentTypeComboBox.getValue();

        if (name == null || name.isBlank()) {
            messageLabel.setText("Please enter your full name.");
            return;
        }

        if (email == null || email.isBlank()) {
            messageLabel.setText("Please enter your DLSU email.");
            return;
        }

        if (password == null || password.isBlank()) {
            messageLabel.setText("Please enter your password.");
            return;
        }

        if (universityID == null || universityID.isBlank()) {
            messageLabel.setText("Please enter your university ID.");
            return;
        }

        if (program == null) {
            messageLabel.setText("Please select your program.");
            return;
        }

        if (type == null) {
            messageLabel.setText("Please select your student type.");
            return;
        }

        String result;

        if ("Normal".equals(type)) {

            result = App.getStudentController().addNormalStudent(
                    universityID,
                    name,
                    email,
                    password,
                    program.getProgramID()
            );

        } else if ("Irregular".equals(type)) {

            result = App.getStudentController().addIrregularStudent(
                    universityID,
                    name,
                    email,
                    password,
                    program.getProgramID()
            );

        } else {

            ProgramModel previous = previousProgramComboBox.getValue();

            if (previous == null) {
                messageLabel.setText(
                        "Please select your previous program."
                );
                return;
            }

            result = App.getStudentController().addShifteeStudent(
                    universityID,
                    name,
                    email,
                    password,
                    program.getProgramID(),
                    previous.getProgramID()
            );
        }

        if (result != null) {
            messageLabel.setText(result);
            return;
        }

        messageLabel.setText(
                "Account created successfully. You can now log in."
        );
    }

    @FXML
    private void backToLogin() {
        try {
            App.showPage("login.fxml");
        } catch (IOException e) {
            e.printStackTrace();
            messageLabel.setText(
                    "Unable to return to the login page."
            );
        }
    }
}