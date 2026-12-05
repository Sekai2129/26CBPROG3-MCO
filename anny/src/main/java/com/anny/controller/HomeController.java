package com.anny.controller;

import com.anny.App;
import com.anny.model.ProgramModel;

import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.util.StringConverter;

import java.io.IOException;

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
}
