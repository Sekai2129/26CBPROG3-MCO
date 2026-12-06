package com.anny.controller;

import com.anny.App;
import com.anny.model.*;
import com.anny.service.AnnotatedFlowchartController;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Alert;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.control.Separator;

import javafx.scene.input.ClipboardContent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class FlowchartController {

    @FXML private Label programLabel;
    @FXML private Button saveButton;
    @FXML private Button undoButton;
    @FXML private Button redoButton;
    @FXML private Button originalPreviewButton;
    @FXML private Button resetOriginalButton;

    @FXML private Label totalUnitsLabel;
    @FXML private HBox termColumnsBox;

    @FXML private Label courseCodeLabel;
    @FXML private Label courseNameLabel;
    @FXML private Label courseUnitsLabel;
    @FXML private Label prerequisitesLabel;
    @FXML private Label validationLabel;

    @FXML private ComboBox<CourseStatus> courseStatusComboBox;

    @FXML private Label detailsTitleLabel;
    @FXML private Label courseCodeHeadingLabel;
    @FXML private Label courseNameHeadingLabel;
    @FXML private Label unitsHeadingLabel;
    @FXML private Label statusHeadingLabel;
    @FXML private Label prerequisitesHeadingLabel;

    private AnnotatedCourseModel selectedCourse;
    private AnnotatedFlowchartController planController;
    private AnnotatedFlowchartModel plan;
    private StudentModel currentStudent;

    private boolean termSelected = false;
    private boolean updatingStatusControl = false;
    private boolean originalPreview = false;

    private int selectedYear;
    private int selectedTerm;

    @FXML
    public void initialize() {

        ProgramModel selectedProgram = App.getSelectedProgramModel();

        if (selectedProgram == null) {
            programLabel.setText("No program selected");
            totalUnitsLabel.setText("0");
            showMessage("No program selected.");
            return;
        }

        programLabel.setText(
            selectedProgram.getProgramName()
            + " (" + selectedProgram.getProgramCode() + ")"
        );

        currentStudent = App.getLoginController().getCurrentStudent();

        if (currentStudent == null) {
            try {
                App.showPage("login.fxml");
            } catch (IOException e) {
                e.printStackTrace();
            }
            return;
        }

        if (currentStudent.getProgram().getProgramID()
                != selectedProgram.getProgramID()) {
            showMessage("The logged-in student belongs to another program.");
            return;
        }

        planController = App.getFlowchartController();
        plan = planController.getPlanFor(currentStudent);

        if (plan == null) {
            String result = planController.createPlan(currentStudent);

            if (result != null) {
                showMessage(result);
                return;
            }

            plan = planController.getPlanFor(currentStudent);
        }

        if (plan == null) {
            showMessage("Unable to load your flowchart.");
            return;
        }

        totalUnitsLabel.setText(
            String.valueOf(plan.getCountedUnits())
        );

        courseStatusComboBox.getItems().setAll(CourseStatus.values());

        courseStatusComboBox.setOnAction(event -> handleStatusChange());

        loadCourses();
        updateHistoryButtons();
        updateResetButton();
    }

    // ---------- Course status ----------

    private void handleStatusChange() {

        if (updatingStatusControl || originalPreview) {
            return;
        }

        CourseStatus selectedStatus = courseStatusComboBox.getValue();

        if (selectedStatus == null) {
            return;
        }

        String result;

        if (termSelected) {

            result = planController.setTermCourseStatuses(
                currentStudent,
                selectedYear,
                selectedTerm,
                selectedStatus
            );

        } else {

            if (selectedCourse == null) {
                return;
            }

            String courseCode = selectedCourse.getCourse().getCourseCode();

            result = planController.setCourseStatus(
                currentStudent,
                courseCode,
                selectedStatus
            );
        }

        if (result != null) {
            validationLabel.setText(result);
            return;
        }

        refreshAfterChange();
    }

    // ---------- Loading and displaying courses ----------

    private void loadCourses() {

        termColumnsBox.getChildren().clear();

        List<AnnotatedCourseModel> prerequisiteCourses =
            selectedCourse == null
                ? List.of()
                : plan.getPrerequisiteCourses(selectedCourse);

        List<AnnotatedCourseModel> dependentCourses =
            selectedCourse == null
                ? List.of()
                : plan.getDependentCourses(selectedCourse);

        int maxYear = plan.getBaseFlowchart()
            .getDefaultCourses()
            .stream()
            .mapToInt(FlowchartCourseModel::getDefaultYear)
            .max()
            .orElse(1);

        for (FlexibleCourseSlotModel slot :
                plan.getBaseFlowchart().getFlexibleSlots()) {
            maxYear = Math.max(maxYear, slot.getDefaultYear());
        }

        maxYear += plan.getAnnotatedExtraYears();

        for (AnnotatedCourseModel ac : plan.getCourses()) {
            maxYear = Math.max(maxYear, ac.getYear());

            if (originalPreview) {
                int[] originalPosition = getOriginalPosition(ac);

                if (originalPosition != null) {
                    maxYear = Math.max(maxYear, originalPosition[0]);
                }
            }
        }

        for (int year = 1; year <= maxYear; year++) {

            final int displayedYear = year;

            VBox yearSection = new VBox(8);

            yearSection.setPrefWidth(520);
            yearSection.setMinWidth(520);
            yearSection.setMaxWidth(520);

            yearSection.setStyle(
                "-fx-background-color: #eef1ef;"
                + "-fx-background-radius: 10;"
                + "-fx-padding: 15;"
            );

            Label yearHeading = new Label("Year " + year);
            yearHeading.setStyle(
                "-fx-font-size: 18px;"
                + "-fx-font-weight: bold;"
            );

            HBox termsRow = new HBox(8);

            for (int term = 1; term <= 3; term++) {

                final int targetYear = year;
                final int targetTerm = term;

                VBox column = new VBox(8);

                column.setPrefWidth(155);
                column.setMinWidth(155);
                column.setMaxWidth(155);
                column.setPrefHeight(350);

                column.setStyle(
                    "-fx-background-color: white;"
                    + "-fx-background-radius: 8;"
                    + "-fx-padding: 12;"
                );

                Label heading = new Label("Term " + term);
                heading.setStyle("-fx-font-weight: bold;");

                if (!originalPreview) {
                    heading.setOnMouseClicked(event ->
                        showTermDetails(targetYear, targetTerm)
                    );

                    column.setOnMouseClicked(event -> {
                        if (event.getTarget() == column) {
                            showTermDetails(targetYear, targetTerm);
                        }
                    });
                }

                column.getChildren().add(heading);
                column.getChildren().add(new Separator());

                int displayedUnits = 0;

                for (AnnotatedCourseModel ac : plan.getCourses()) {

                    int courseYear = ac.getYear();
                    int courseTerm = ac.getTerm();

                    if (originalPreview) {
                        int[] originalPosition = getOriginalPosition(ac);

                        if (originalPosition != null) {
                            courseYear = originalPosition[0];
                            courseTerm = originalPosition[1];
                        }
                    }

                    if (courseYear != targetYear || courseTerm != targetTerm) {
                        continue;
                    }

                    CourseModel course = ac.getCourse();
                    displayedUnits += ac.getCountedUnits();

                    boolean invalid = !originalPreview
                        && plan.hasInvalidRequisiteRelationship(ac);

                    Button courseButton = new Button(
                        course.getCourseCode()
                        + " | "
                        + ac.getCountedUnits()
                    );

                    courseButton.setMaxWidth(Double.MAX_VALUE);

                    String baseStyle =
                        "-fx-font-family: 'Arial';"
                        + "-fx-font-size: 12px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-alignment: CENTER_LEFT;"
                        + "-fx-padding: 9 10 9 10;"
                        + "-fx-min-height: 34px;";

                    String highlightStyle = "";

                    if (!originalPreview) {

                        if (ac == selectedCourse) {
                            highlightStyle =
                                "-fx-border-color: #d97706;"
                                + "-fx-border-width: 2;"
                                + "-fx-border-radius: 6;";
                        } else if (prerequisiteCourses.contains(ac)) {
                            highlightStyle =
                                "-fx-border-color: #7c3aed;"
                                + "-fx-border-width: 2;"
                                + "-fx-border-radius: 6;";
                        } else if (dependentCourses.contains(ac)) {
                            highlightStyle =
                                "-fx-border-color: #0284c7;"
                                + "-fx-border-width: 2;"
                                + "-fx-border-radius: 6;";
                        }
                    }

                    if (invalid) {
                        courseButton.setStyle(
                            "-fx-background-color: #b3261e;"
                            + "-fx-text-fill: white;"
                            + baseStyle
                            + highlightStyle
                        );

                    } else if (ac.getStatus() == CourseStatus.TAKING) {
                        courseButton.setStyle(
                            "-fx-background-color: #2563a6;"
                            + "-fx-text-fill: white;"
                            + baseStyle
                            + highlightStyle
                        );

                    } else if (ac.getStatus() == CourseStatus.COMPLETED) {
                        courseButton.setStyle(
                            "-fx-background-color: #21804b;"
                            + "-fx-text-fill: white;"
                            + baseStyle
                            + highlightStyle
                        );

                    } else {
                        courseButton.setStyle(
                            "-fx-background-color: #f1f2f2;"
                            + "-fx-text-fill: #222222;"
                            + baseStyle
                            + highlightStyle
                        );
                    }

                    if (!originalPreview) {

                        courseButton.setOnAction(event -> {
                            showCourseDetails(ac);
                            loadCourses();
                        });

                        courseButton.setOnDragDetected(event -> {

                            Dragboard dragboard =
                                courseButton.startDragAndDrop(TransferMode.MOVE);

                            ClipboardContent content = new ClipboardContent();
                            content.putString(course.getCourseCode());

                            dragboard.setContent(content);
                            event.consume();
                        });
                    }

                    column.getChildren().add(courseButton);
                }

                Region spacer = new Region();
                VBox.setVgrow(spacer, Priority.ALWAYS);
                column.getChildren().add(spacer);

                column.getChildren().add(new Separator());

                Label termTotal = new Label(
                    "Total: " + displayedUnits + " units"
                );

                termTotal.setStyle(
                    "-fx-font-weight: bold;"
                    + "-fx-font-size: 12px;"
                );

                column.getChildren().add(termTotal);

                if (!originalPreview) {

                    column.setOnDragOver(event -> {

                        if (event.getGestureSource() != column
                                && event.getDragboard().hasString()) {
                            event.acceptTransferModes(TransferMode.MOVE);
                        }

                        event.consume();
                    });

                    column.setOnDragDropped(event -> {

                        Dragboard dragboard = event.getDragboard();
                        boolean success = false;

                        if (dragboard.hasString()) {

                            String courseCode = dragboard.getString();

                            String result = planController.moveCourse(
                                currentStudent,
                                courseCode,
                                targetYear,
                                targetTerm
                            );

                            if (result == null) {

                                success = true;

                                selectedCourse = plan.findCourse(courseCode);
                                termSelected = false;

                                refreshAfterChange();

                                validationLabel.setText(
                                    "Course moved successfully."
                                );

                            } else {
                                validationLabel.setText(result);
                            }
                        }

                        event.setDropCompleted(success);
                        event.consume();
                    });
                }

                termsRow.getChildren().add(column);
            }

            yearSection.getChildren().add(yearHeading);
            yearSection.getChildren().add(termsRow);

            termColumnsBox.getChildren().add(yearSection);
        }
    }

    // ---------- Course details ----------

    private void showCourseDetails(AnnotatedCourseModel ac) {

        if (originalPreview) {
            return;
        }

        termSelected = false;
        selectedCourse = ac;

        detailsTitleLabel.setText("Course Details");

        courseCodeHeadingLabel.setText("Course Code");
        courseNameHeadingLabel.setText("Course Name");
        unitsHeadingLabel.setText("Units");
        statusHeadingLabel.setText("Course Status");
        prerequisitesHeadingLabel.setText("Prerequisites");

        prerequisitesHeadingLabel.setVisible(true);
        prerequisitesHeadingLabel.setManaged(true);
        prerequisitesLabel.setVisible(true);
        prerequisitesLabel.setManaged(true);

        CourseModel course = ac.getCourse();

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

        updatingStatusControl = true;
        courseStatusComboBox.setValue(ac.getStatus());
        courseStatusComboBox.setPromptText("Select status");
        updatingStatusControl = false;

        String placementWarning = plan.checkPlacement(
            ac, ac.getYear(), ac.getTerm()
        );

        validationLabel.setText(
            "Status: " + ac.getStatus()
            + "\n"
            + (placementWarning == null
                ? "Current placement is valid."
                : "Warning: " + placementWarning)
        );

        updateResetButton();
    }

    // ---------- Term details ----------

    private void showTermDetails(int year, int term) {

        if (originalPreview) {
            return;
        }

        selectedCourse = null;
        termSelected = true;

        selectedYear = year;
        selectedTerm = term;

        List<AnnotatedCourseModel> termCourses =
            plan.getCoursesForTerm(year, term);

        detailsTitleLabel.setText("Term Editor");

        courseCodeHeadingLabel.setText("Selected Term");
        courseCodeLabel.setText(
            "Year " + year + ", Term " + term
        );

        courseNameHeadingLabel.setText("Courses in this Term");

        if (termCourses.isEmpty()) {
            courseNameLabel.setText("No courses assigned.");
        } else {

            StringBuilder courseList = new StringBuilder();

            for (AnnotatedCourseModel ac : termCourses) {
                courseList.append(ac.getCourse().getCourseCode())
                    .append(" (")
                    .append(ac.getStatus())
                    .append(")")
                    .append("\n");
            }

            courseNameLabel.setText(courseList.toString().trim());
        }

        unitsHeadingLabel.setText("Total Units");
        courseUnitsLabel.setText(
            plan.getCountedUnits(year, term) + " units"
        );

        statusHeadingLabel.setText("Apply Status to All Courses");

        prerequisitesHeadingLabel.setVisible(false);
        prerequisitesHeadingLabel.setManaged(false);
        prerequisitesLabel.setVisible(false);
        prerequisitesLabel.setManaged(false);

        updateTermStatusDropdown(termCourses);

        validationLabel.setText(
            termCourses.isEmpty()
                ? "This term has no courses to update."
                : "Choose a status above to apply it to every course in this term."
        );

        updateResetButton();
        loadCourses();
    }

    // ---------- Clear selection ----------

    private void clearSelection() {

        if (originalPreview) {
            return;
        }

        selectedCourse = null;
        termSelected = false;

        detailsTitleLabel.setText("Course Details");

        courseCodeHeadingLabel.setText("Course Code");
        courseCodeLabel.setText("Select a course");

        courseNameHeadingLabel.setText("Course Name");
        courseNameLabel.setText("No course selected");

        unitsHeadingLabel.setText("Units");
        courseUnitsLabel.setText("-");

        statusHeadingLabel.setText("Course Status");

        prerequisitesHeadingLabel.setVisible(true);
        prerequisitesHeadingLabel.setManaged(true);

        prerequisitesLabel.setVisible(true);
        prerequisitesLabel.setManaged(true);
        prerequisitesLabel.setText("-");

        updatingStatusControl = true;
        courseStatusComboBox.setValue(null);
        courseStatusComboBox.setPromptText("Select status");
        updatingStatusControl = false;

        validationLabel.setText("Select a course or term.");

        updateResetButton();
        loadCourses();
    }

    // ---------- Term status dropdown ----------

    private void updateTermStatusDropdown(
            List<AnnotatedCourseModel> termCourses) {

        updatingStatusControl = true;

        if (termCourses.isEmpty()) {

            courseStatusComboBox.setValue(null);
            courseStatusComboBox.setPromptText("No courses");

        } else {

            CourseStatus firstStatus = termCourses.get(0).getStatus();
            boolean sameStatus = true;

            for (AnnotatedCourseModel ac : termCourses) {
                if (ac.getStatus() != firstStatus) {
                    sameStatus = false;
                    break;
                }
            }

            if (sameStatus) {
                courseStatusComboBox.setValue(firstStatus);
                courseStatusComboBox.setPromptText("Select status");
            } else {
                courseStatusComboBox.setValue(null);
                courseStatusComboBox.setPromptText("Mixed statuses");
            }
        }

        updatingStatusControl = false;
    }

    // ---------- Undo and redo ----------

    @FXML
    private void handleUndo() {

        if (originalPreview || currentStudent == null) {
            return;
        }

        if (planController.undo(currentStudent)) {
            refreshAfterChange();
            validationLabel.setText("Last change undone.");
        }

    }

    @FXML
    private void handleRedo() {

        if (originalPreview || currentStudent == null) {
            return;
        }

        if (planController.redo(currentStudent)) {
            refreshAfterChange();
            validationLabel.setText("Change restored.");
        }
    }

    private void updateHistoryButtons() {

        if (undoButton != null) {
            undoButton.setDisable(
                originalPreview || !planController.canUndo(currentStudent)
            );
        }

        if (redoButton != null) {
            redoButton.setDisable(
                originalPreview || !planController.canRedo(currentStudent)
            );
        }
    }

    // ---------- Original curriculum preview ----------

    @FXML
    private void handleOriginalPreviewPressed() {

        if (plan == null || originalPreview) {
            return;
        }

        originalPreview = true;

        saveButton.setDisable(true);
        courseStatusComboBox.setDisable(true);
        resetOriginalButton.setDisable(true);

        updateHistoryButtons();

        originalPreviewButton.setText("Viewing original...");
        validationLabel.setText(
            "Previewing the original prescribed curriculum. Release to return."
        );

        loadCourses();
    }

    @FXML
    private void handleOriginalPreviewReleased() {

        if (!originalPreview) {
            return;
        }

        originalPreview = false;

        saveButton.setDisable(false);
        courseStatusComboBox.setDisable(false);

        originalPreviewButton.setText("Hold to view original");

        loadCourses();

        if (termSelected) {
            showTermDetails(selectedYear, selectedTerm);
        } else if (selectedCourse != null) {

            AnnotatedCourseModel current =
                plan.findCourse(selectedCourse.getCourse().getCourseCode());

            if (current != null) {
                showCourseDetails(current);
            } else {
                clearSelection();
            }

        } else {
            updateResetButton();
        }

        updateHistoryButtons();
    }

    // ---------- Reset course to original position ----------

    @FXML
    private void handleResetOriginal() {

        if (originalPreview || selectedCourse == null) {
            return;
        }

        int[] originalPosition = getOriginalPosition(selectedCourse);

        if (originalPosition == null) {
            validationLabel.setText(
                "The original position for this course could not be found."
            );
            return;
        }

        if (selectedCourse.getYear() == originalPosition[0]
                && selectedCourse.getTerm() == originalPosition[1]) {
            validationLabel.setText(
                "This course is already in its original position."
            );
            updateResetButton();
            return;
        }

        String courseCode = selectedCourse.getCourse().getCourseCode();

        String result = planController.moveCourse(
            currentStudent,
            courseCode,
            originalPosition[0],
            originalPosition[1]
        );

        if (result != null) {
            validationLabel.setText(result);
            return;
        }

        selectedCourse = plan.findCourse(courseCode);

        refreshAfterChange();

        validationLabel.setText(
            courseCode + " was returned to its original position."
        );
    }

    /**
     * Returns the prescribed year and term for a course.
     * Flexible courses use their flexible slot's original position.
     */
    private int[] getOriginalPosition(AnnotatedCourseModel ac) {

        if (ac == null) {
            return null;
        }

        String slotCode = ac.getFlexibleSlotCode();

        if (slotCode != null && !slotCode.isBlank()) {

            FlexibleCourseSlotModel slot =
                plan.findFlexibleSlot(slotCode);

            if (slot != null) {
                return new int[] {
                    slot.getDefaultYear(),
                    slot.getDefaultTerm()
                };
            }
        }

        CourseModel course = ac.getCourse();

        for (FlowchartCourseModel fc :
                plan.getBaseFlowchart().getDefaultCourses()) {

            if (fc.getCourse().getCourseCode()
                    .equals(course.getCourseCode())) {

                return new int[] {
                    fc.getDefaultYear(),
                    fc.getDefaultTerm()
                };
            }
        }

        // Fallback for a course that belongs to a flexible slot
        // but does not have its slot code recorded.
        for (FlexibleCourseSlotModel slot :
                plan.getBaseFlowchart().getFlexibleSlots()) {

            if (slot.isEligible(course)) {
                return new int[] {
                    slot.getDefaultYear(),
                    slot.getDefaultTerm()
                };
            }
        }

        return null;
    }

    private void updateResetButton() {

        if (resetOriginalButton == null) {
            return;
        }

        if (originalPreview || selectedCourse == null) {
            resetOriginalButton.setDisable(true);
            return;
        }

        int[] originalPosition = getOriginalPosition(selectedCourse);

        resetOriginalButton.setDisable(
            originalPosition == null
            || (selectedCourse.getYear() == originalPosition[0]
                && selectedCourse.getTerm() == originalPosition[1])
        );
    }

    // ---------- Refresh after a plan change ----------

    private void refreshAfterChange() {

        totalUnitsLabel.setText(
            String.valueOf(plan.getCountedUnits())
        );

        loadCourses();
        updateHistoryButtons();
        updateResetButton();

        if (termSelected) {
            showTermDetails(selectedYear, selectedTerm);
            return;
        }

        if (selectedCourse != null) {

            String courseCode =
                selectedCourse.getCourse().getCourseCode();

            AnnotatedCourseModel updatedCourse = plan.findCourse(courseCode);

            if (updatedCourse != null) {
                showCourseDetails(updatedCourse);
            } else {
                clearSelection();
            }
        }
    }

    // ---------- Messages and saving ----------

    private void showMessage(String message) {

        termColumnsBox.getChildren().clear();
        termColumnsBox.getChildren().add(new Label(message));
    }

    @FXML
    private void handleSavePlan() {

        if (currentStudent == null || planController == null
                || originalPreview) {
            return;
        }

        String result = planController.saveDraft(currentStudent);

        Alert alert;

        if (result == null) {
            alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Plan Saved");
            alert.setHeaderText(null);
            alert.setContentText(
                "Your plan has been saved successfully."
            );
        } else {
            alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Save Failed");
            alert.setHeaderText(null);
            alert.setContentText(result);
        }

        alert.showAndWait();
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