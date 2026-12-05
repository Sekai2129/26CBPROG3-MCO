package com.anny.controller;

import com.anny.App;
import com.anny.model.CourseModel;
import com.anny.model.FlowchartModel;
import com.anny.model.ProgramModel;
import com.anny.model.FlowchartCourseModel;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.io.IOException;

public class FlowchartController {

    @FXML
    private Label programLabel;

    @FXML
    private Label totalUnitsLabel;

    @FXML
    private HBox termColumnsBox;

    @FXML
    private Label courseCodeLabel;

    @FXML
    private Label courseNameLabel;

    @FXML
    private Label courseUnitsLabel;

    @FXML
    private Label prerequisitesLabel;

    @FXML
    private Label validationLabel;

    private FlowchartModel flowchart;

    @FXML
    public void initialize() {

        ProgramModel selectedProgram = App.getSelectedProgramModel();

        if (selectedProgram == null) {
            programLabel.setText("No program selected");
            totalUnitsLabel.setText("0");
            return;
        }

        programLabel.setText(
            selectedProgram.getProgramName()
            + " (" + selectedProgram.getProgramCode() + ")"
        );

        // Retrieve the selected program's curriculum
        flowchart = App.getDatabase().findFlowchartByProgram(
            selectedProgram.getProgramID()
        );

        System.out.println("Selected program: " + selectedProgram.getProgramCode());
        System.out.println("Program ID: " + selectedProgram.getProgramID());
        System.out.println("Flowchart found: " + (flowchart != null));

        if (flowchart != null) {
            System.out.println("Courses in flowchart: " + flowchart.getDefaultCourses().size());
            System.out.println("Total units: " + flowchart.getTotalUnits());
            System.out.println("Non-academic units: " + App.getDatabase().getTotalNonAcademicUnits());
        }

        if (flowchart == null) {
            totalUnitsLabel.setText("0");
            termColumnsBox.getChildren().clear();

            Label message = new Label(
                "No curriculum is available for this program."
            );

            termColumnsBox.getChildren().add(message);
            return;
        }

        // Display the curriculum's total units
        totalUnitsLabel.setText(
            String.valueOf(flowchart.getTotalUnits())
        );

        loadCourses();
    }

    private void loadCourses() {

        termColumnsBox.getChildren().clear();

        // Find the highest academic year in the curriculum
        int maxYear = 1;

        for (FlowchartCourseModel fc : flowchart.getDefaultCourses()) {
            if (fc.getDefaultYear() > maxYear) {
                maxYear = fc.getDefaultYear();
            }
        }

        // Generate three term columns for every academic year
        for (int year = 1; year <= maxYear; year++) {

            for (int term = 1; term <= 3; term++) {

                VBox column = new VBox(10);

                column.setPrefWidth(220);
                column.setMinWidth(220);

                column.setStyle(
                    "-fx-background-color: white;"
                    + "-fx-background-radius: 8;"
                    + "-fx-padding: 15 12 15 12;"
                );

                Label heading = new Label(
                    "Year " + year + " - Term " + term
                );

                heading.setStyle("-fx-font-weight: bold;");

                column.getChildren().add(heading);

                javafx.scene.control.Separator separator =
                    new javafx.scene.control.Separator();

                column.getChildren().add(separator);

                // Retrieve courses assigned to this term
                for (FlowchartCourseModel fc :
                        flowchart.getCoursesForTerm(year, term)) {

                    CourseModel course = fc.getCourse();

                    Button courseButton = new Button(
                        course.getCourseCode()
                    );

                    courseButton.setMaxWidth(Double.MAX_VALUE);

                    courseButton.setStyle(
                        "-fx-background-color: #e8f2ec;"
                        + "-fx-text-fill: #176b45;"
                        + "-fx-font-weight: bold;"
                        + "-fx-alignment: CENTER_LEFT;"
                    );

                    courseButton.setOnAction(event -> {
                        showCourseDetails(course);
                    });

                    Label courseTitle = new Label(
                        course.getCourseTitle()
                    );

                    courseTitle.setWrapText(true);

                    Label courseUnits = new Label(
                        course.getCourseUnits() + " units"
                    );

                    courseUnits.setStyle(
                        "-fx-text-fill: #777777;"
                        + "-fx-font-size: 11px;"
                    );

                    VBox courseCard = new VBox(
                        5,
                        courseButton,
                        courseTitle,
                        courseUnits
                    );

                    courseCard.setStyle(
                        "-fx-background-color: #f7f9f8;"
                        + "-fx-background-radius: 6;"
                        + "-fx-padding: 10;"
                    );

                    column.getChildren().add(courseCard);
                }

                termColumnsBox.getChildren().add(column);
            }
        }
    }

    private void showCourseDetails(CourseModel course) {

        courseCodeLabel.setText(course.getCourseCode());

        courseNameLabel.setText(course.getCourseTitle());

        courseUnitsLabel.setText(
            course.getCourseUnits() + " units"
        );

        prerequisitesLabel.setText(
            course.getRequisites().isEmpty()
                ? "None"
                : "Prerequisites available"
        );

        validationLabel.setText(
            "Part of the prescribed curriculum."
        );
    }

    @FXML
    private void goBack() {

        try {
            App.showPage("home.fxml");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
