package com.anny.controller;

import com.anny.App;
import com.anny.model.*;
import com.anny.service.AnnotatedFlowchartController;

import javafx.fxml.FXML;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.GridPane;
import javafx.geometry.Insets;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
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
    @FXML private Button removeCourseButton;

    @FXML private Label totalUnitsLabel;
    @FXML private HBox termColumnsBox;

    @FXML private Label courseCodeLabel;
    @FXML private Label courseNameLabel;
    @FXML private Label courseUnitsLabel;
    @FXML private Label prerequisitesLabel;
    @FXML private Label validationLabel;

    @FXML private ComboBox<Object> courseStatusComboBox;
    @FXML private Label flexibleCourseHeadingLabel;
    @FXML private ComboBox<CourseModel> flexibleCourseComboBox;

    @FXML private Label detailsTitleLabel;
    @FXML private Label courseCodeHeadingLabel;
    @FXML private Label courseNameHeadingLabel;
    @FXML private Label unitsHeadingLabel;
    @FXML private Label statusHeadingLabel;
    @FXML private Label prerequisitesHeadingLabel;

    private AnnotatedCourseModel selectedCourse;
    private FlexibleCourseSlotModel selectedFlexibleSlot;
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

        flexibleCourseComboBox.setOnAction(
            event -> handleFlexibleCourseChange()
        );

        loadCourses();
        updateHistoryButtons();
        updateResetButton();
        updateCourseActionButtons();
    }

    // ---------- Course actions ----------


    @FXML
    private void handleAddCourse() {

        if (originalPreview || plan == null || currentStudent == null) {
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Add Course");
        dialog.setHeaderText(
            "Choose a course and where it belongs in your plan."
        );

        ButtonType addButtonType = new ButtonType(
            "Add", ButtonType.OK.getButtonData()
        );

        dialog.getDialogPane().getButtonTypes().addAll(
            addButtonType, ButtonType.CANCEL
        );

        ComboBox<String> courseTypeComboBox = new ComboBox<>();
        courseTypeComboBox.getItems().addAll(
            "Regular course",
            "Flexible GE slot",
            "Custom course"
        );
        courseTypeComboBox.setValue("Regular course");
        courseTypeComboBox.setMaxWidth(Double.MAX_VALUE);

        ComboBox<String> slotComboBox = new ComboBox<>();
        slotComboBox.setMaxWidth(Double.MAX_VALUE);

        ComboBox<String> courseComboBox = new ComboBox<>();
        courseComboBox.setMaxWidth(Double.MAX_VALUE);
        courseComboBox.setPromptText(
            "All prescribed courses are already in your plan"
        );

        TextField customCodeField = new TextField();
        customCodeField.setPromptText("Example: CS123");

        TextField customTitleField = new TextField();
        customTitleField.setPromptText("Enter course title");

        TextField customUnitsField = new TextField();
        customUnitsField.setPromptText("Academic units");

        ComboBox<Integer> yearComboBox = new ComboBox<>();
        ComboBox<Integer> termComboBox = new ComboBox<>();
        ComboBox<CourseStatus> statusComboBox = new ComboBox<>();

        int maxYear = plan.getBaseFlowchart().getDefaultCourses().stream()
            .mapToInt(FlowchartCourseModel::getDefaultYear)
            .max()
            .orElse(1);

        for (FlexibleCourseSlotModel slot :
                plan.getBaseFlowchart().getFlexibleSlots()) {
            maxYear = Math.max(maxYear, slot.getDefaultYear());
        }

        for (AnnotatedCourseModel course : plan.getCourses()) {
            maxYear = Math.max(maxYear, course.getYear());
        }

        maxYear += plan.getAnnotatedExtraYears() + 2;

        for (int year = 1; year <= maxYear; year++) {
            yearComboBox.getItems().add(year);
        }

        termComboBox.getItems().addAll(1, 2, 3);
        statusComboBox.getItems().setAll(CourseStatus.values());
        statusComboBox.setValue(CourseStatus.PLANNED);

        yearComboBox.setValue(1);
        termComboBox.setValue(1);

        Map<String, FlowchartCourseModel> regularCourses =
            new LinkedHashMap<>();

        Map<String, FlexibleCourseSlotModel> flexibleSlots =
            new LinkedHashMap<>();

        for (FlowchartCourseModel flowchartCourse :
                plan.getBaseFlowchart().getDefaultCourses()) {

            String code = flowchartCourse.getCourse().getCourseCode();

            if (plan.findCourse(code) == null) {
                regularCourses.put(
                    code + " - " + flowchartCourse.getCourse().getCourseTitle(),
                    flowchartCourse
                );
            }
        }

        for (FlexibleCourseSlotModel slot :
                plan.getBaseFlowchart().getFlexibleSlots()) {

            String assignedCourse = "";

            AnnotatedCourseModel assignment =
                plan.findCourseForFlexibleSlot(slot.getSlotCode());

            if (assignment != null) {
                assignedCourse = " (" + assignment.getCourse().getCourseCode() + ")";
            }

            String label = slot.getSlotCode()
                + " - " + slot.getSlotTitle()
                + assignedCourse;

            flexibleSlots.put(label, slot);
            slotComboBox.getItems().add(label);
        }

        Label customWarning = new Label(
            "Custom courses are manually added and are not part of "
            + "your official program curriculum."
        );
        customWarning.setWrapText(true);
        customWarning.setStyle("-fx-text-fill: #666666;");

        Runnable updateCourseChoices = () -> {

            courseComboBox.getItems().clear();

            boolean regularSelected =
                "Regular course".equals(courseTypeComboBox.getValue());

            boolean flexibleSelected =
                "Flexible GE slot".equals(courseTypeComboBox.getValue());

            boolean customSelected =
                "Custom course".equals(courseTypeComboBox.getValue());

            slotComboBox.setVisible(flexibleSelected);
            slotComboBox.setManaged(flexibleSelected);

            courseComboBox.setVisible(!customSelected);
            courseComboBox.setManaged(!customSelected);

            customCodeField.setVisible(customSelected);
            customCodeField.setManaged(customSelected);

            customTitleField.setVisible(customSelected);
            customTitleField.setManaged(customSelected);

            customUnitsField.setVisible(customSelected);
            customUnitsField.setManaged(customSelected);

            customWarning.setVisible(customSelected);
            customWarning.setManaged(customSelected);

            if (regularSelected) {

                courseComboBox.getItems().setAll(regularCourses.keySet());

                if (!regularCourses.isEmpty()) {

                    courseComboBox.getSelectionModel().selectFirst();

                    FlowchartCourseModel selected =
                        regularCourses.get(courseComboBox.getValue());

                    yearComboBox.setValue(selected.getDefaultYear());
                    termComboBox.setValue(selected.getDefaultTerm());

                } else {
                    courseComboBox.setPromptText(
                        "All prescribed courses are already in your plan"
                    );
                }

            } else if (flexibleSelected) {

                if (!slotComboBox.getItems().isEmpty()
                        && slotComboBox.getValue() == null) {
                    slotComboBox.getSelectionModel().selectFirst();
                }

                FlexibleCourseSlotModel selectedSlot =
                    flexibleSlots.get(slotComboBox.getValue());

                if (selectedSlot != null) {

                    for (CourseModel eligibleCourse :
                            selectedSlot.getEligibleCourses()) {

                        AnnotatedCourseModel currentAssignment =
                            plan.findCourseForFlexibleSlot(selectedSlot.getSlotCode());

                        boolean isCurrentAssignment =
                            currentAssignment != null
                            && currentAssignment.getCourse().getCourseCode()
                                .equalsIgnoreCase(eligibleCourse.getCourseCode());

                        boolean isUnused =
                            plan.findCourse(eligibleCourse.getCourseCode()) == null;

                        if (isUnused || isCurrentAssignment) {

                            courseComboBox.getItems().add(
                                eligibleCourse.getCourseCode()
                                + " - "
                                + eligibleCourse.getCourseTitle()
                            );
                        }
                    }

                    if (!courseComboBox.getItems().isEmpty()) {
                        courseComboBox.getSelectionModel().selectFirst();
                    }

                    yearComboBox.setValue(selectedSlot.getDefaultYear());
                    termComboBox.setValue(selectedSlot.getDefaultTerm());
                }
            }
        };

        courseTypeComboBox.setOnAction(event ->
            updateCourseChoices.run()
        );

        slotComboBox.setOnAction(event -> {
            if ("Flexible GE slot".equals(courseTypeComboBox.getValue())) {
                updateCourseChoices.run();
            }
        });

        courseComboBox.setOnAction(event -> {

            if ("Regular course".equals(courseTypeComboBox.getValue())) {

                FlowchartCourseModel selected =
                    regularCourses.get(courseComboBox.getValue());

                if (selected != null) {
                    yearComboBox.setValue(selected.getDefaultYear());
                    termComboBox.setValue(selected.getDefaultTerm());
                }
            }
        });

        updateCourseChoices.run();

        GridPane content = new GridPane();
        content.setHgap(10);
        content.setVgap(10);
        content.setPadding(new Insets(10));

        content.addRow(0, new Label("Course type"), courseTypeComboBox);
        content.addRow(1, new Label("Flexible slot"), slotComboBox);
        content.addRow(2, new Label("Course"), courseComboBox);
        content.addRow(3, new Label("Course code"), customCodeField);
        content.addRow(4, new Label("Course title"), customTitleField);
        content.addRow(5, new Label("Academic units"), customUnitsField);

        content.add(customWarning, 0, 6, 2, 1);

        content.addRow(7, new Label("Year"), yearComboBox);
        content.addRow(8, new Label("Term"), termComboBox);
        content.addRow(9, new Label("Status"), statusComboBox);

        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().setMinWidth(460);

        Optional<ButtonType> result = dialog.showAndWait();

        if (result.isEmpty() || result.get() != addButtonType) {
            return;
        }

        if (yearComboBox.getValue() == null
                || termComboBox.getValue() == null
                || statusComboBox.getValue() == null) {

            showActionError(
                "Please select a year, term, and status."
            );
            return;
        }

        String courseCode;
        String operationResult;

        if ("Custom course".equals(courseTypeComboBox.getValue())) {

            String customCode = customCodeField.getText().trim();
            String customTitle = customTitleField.getText().trim();

            if (customCode.isEmpty() || customTitle.isEmpty()
                    || customUnitsField.getText().trim().isEmpty()) {

                showActionError(
                    "Please enter the course code, title, and academic units."
                );
                return;
            }

            int academicUnits;

            try {
                academicUnits = Integer.parseInt(
                    customUnitsField.getText().trim()
                );
            } catch (NumberFormatException e) {
                showActionError(
                    "Academic units must be a valid whole number."
                );
                return;
            }

            if (academicUnits < 0) {
                showActionError(
                    "Academic units cannot be negative."
                );
                return;
            }

            courseCode = customCode.toUpperCase();

            Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
            confirmation.setTitle("Add Custom Course");
            confirmation.setHeaderText("Add " + courseCode + "?");
            confirmation.setContentText(
                "Custom courses are not part of your official program curriculum. "
                + "Ensure that the course information and units you enter are accurate. "
                + "Adding a course here does not guarantee that it will be credited "
                + "toward your degree requirements."
            );

            Optional<ButtonType> confirmationResult =
                confirmation.showAndWait();

            if (confirmationResult.isEmpty()
                    || confirmationResult.get() != ButtonType.OK) {
                return;
            }

            operationResult = planController.addCustomCourse(
                currentStudent,
                courseCode,
                customTitle,
                academicUnits,
                yearComboBox.getValue(),
                termComboBox.getValue(),
                statusComboBox.getValue()
            );

        } else {

            if (courseComboBox.getValue() == null) {
                showActionError(
                    "Please select an available course."
                );
                return;
            }

            courseCode = courseComboBox.getValue().split(" - ", 2)[0];

            if ("Regular course".equals(courseTypeComboBox.getValue())) {

                operationResult = planController.addCourse(
                    currentStudent,
                    courseCode,
                    yearComboBox.getValue(),
                    termComboBox.getValue(),
                    statusComboBox.getValue()
                );

            } else {

                FlexibleCourseSlotModel selectedSlot =
                    flexibleSlots.get(slotComboBox.getValue());

                if (selectedSlot == null) {
                    showActionError(
                        "Please select a valid flexible slot."
                    );
                    return;
                }

                operationResult = planController.addFlexibleCourse(
                    currentStudent,
                    selectedSlot.getSlotCode(),
                    courseCode,
                    yearComboBox.getValue(),
                    termComboBox.getValue(),
                    statusComboBox.getValue()
                );
            }
        }

        if (operationResult != null) {
            showActionError(operationResult);
            return;
        }

        selectedCourse = plan.findCourse(courseCode);
        termSelected = false;

        refreshAfterChange();

        validationLabel.setText(
            courseCode + " was added to your plan."
        );
    }


    @FXML
    private void handleRemoveCourse() {

        if (originalPreview || selectedCourse == null) {
            return;
        }

        String courseCode = selectedCourse.getCourse().getCourseCode();

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Remove Course");
        confirmation.setHeaderText("Remove " + courseCode + "?");
        confirmation.setContentText(
                "This course will be removed from your annotated flowchart.");

        Optional<javafx.scene.control.ButtonType> choice =
                confirmation.showAndWait();

        if (choice.isEmpty()
                || choice.get() != javafx.scene.control.ButtonType.OK) {
            return;
        }

        String result = planController.removeCourse(currentStudent, courseCode);

        if (result != null) {
            showActionError(result);
            return;
        }

        selectedCourse = null;
        termSelected = false;
        refreshAfterChange();
        clearSelection();
        validationLabel.setText(courseCode + " was removed from your plan.");
    }

    private void showActionError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Course Action");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void updateCourseActionButtons() {

        if (removeCourseButton != null) {
            removeCourseButton.setDisable(
                originalPreview || selectedCourse == null
            );
        }
    }

    // ---------- Course status ----------

    private void handleStatusChange() {

        if (updatingStatusControl || originalPreview) {
            return;
        }

        Object selectedValue = courseStatusComboBox.getValue();

        if (!(selectedValue instanceof CourseStatus)) {
            return;
        }

        CourseStatus selectedStatus = (CourseStatus) selectedValue;

        String result;

        if (termSelected) {

            result = planController.setTermCourseStatuses(
                currentStudent,
                selectedYear,
                selectedTerm,
                selectedStatus
            );

        } else if (selectedFlexibleSlot != null) {

            AnnotatedCourseModel currentAssignment =
                plan.findCourseForFlexibleSlot(
                    selectedFlexibleSlot.getSlotCode()
                );

            if (currentAssignment == null) {
                validationLabel.setText(
                    "Select a GE course for this slot first."
                );
                return;
            }

            result = planController.setCourseStatus(
                currentStudent,
                currentAssignment.getCourse().getCourseCode(),
                selectedStatus
            );

        } else {

            if (selectedCourse == null) {
                return;
            }

            result = planController.setCourseStatus(
                currentStudent,
                selectedCourse.getCourse().getCourseCode(),
                selectedStatus
            );
        }

        if (result != null) {
            validationLabel.setText(result);
            return;
        }

        refreshAfterChange();
    }

    private void handleFlexibleCourseChange() {

        if (updatingStatusControl || originalPreview
                || selectedFlexibleSlot == null) {
            return;
        }

        CourseModel selectedGE = flexibleCourseComboBox.getValue();

        if (selectedGE == null) {
            return;
        }

        AnnotatedCourseModel currentAssignment =
            plan.findCourseForFlexibleSlot(
                selectedFlexibleSlot.getSlotCode()
            );

        CourseStatus status = currentAssignment == null
            ? CourseStatus.PLANNED
            : currentAssignment.getStatus();

        int year = currentAssignment == null
            ? selectedFlexibleSlot.getDefaultYear()
            : currentAssignment.getYear();

        int term = currentAssignment == null
            ? selectedFlexibleSlot.getDefaultTerm()
            : currentAssignment.getTerm();

        String result = planController.addFlexibleCourse(
            currentStudent,
            selectedFlexibleSlot.getSlotCode(),
            selectedGE.getCourseCode(),
            year,
            term,
            status
        );

        if (result != null) {
            validationLabel.setText(result);
            return;
        }

        refreshAfterChange();

        validationLabel.setText(
            selectedFlexibleSlot.getSlotCode()
            + " was assigned to "
            + selectedGE.getCourseCode() + "."
        );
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

                            AnnotatedCourseModel movedCourse =
                                plan.findCourse(courseCode);

                            String result = planController.moveCourse(
                                currentStudent,
                                courseCode,
                                targetYear,
                                targetTerm
                            );

                            if (result == null) {

                                if (movedCourse != null
                                        && movedCourse.fulfillsFlexibleSlot()) {

                                    selectedFlexibleSlot =
                                        plan.findFlexibleSlot(
                                            movedCourse.getFlexibleSlotCode()
                                        );

                                    selectedCourse = null;

                                } else {

                                    selectedCourse = plan.findCourse(courseCode);
                                    selectedFlexibleSlot = null;
                                }

                                termSelected = false;

                                refreshAfterChange();

                                validationLabel.setText(
                                    courseCode + " was moved to Year "
                                    + targetYear + ", Term " + targetTerm + "."
                                );

                                success = true;

                            } else {
                                validationLabel.setText(result);
                            }
                        }

                        event.setDropCompleted(success);
                        event.consume();
                    });
                }

                column.getChildren().add(heading);
                column.getChildren().add(new Separator());

                int displayedUnits = 0;

                // ---------- Flexible GE slots ----------

                for (FlexibleCourseSlotModel slot :
                        plan.getBaseFlowchart().getFlexibleSlots()) {

                    AnnotatedCourseModel assignment =
                        plan.findCourseForFlexibleSlot(slot.getSlotCode());

                    int slotYear = slot.getDefaultYear();
                    int slotTerm = slot.getDefaultTerm();

                    if (!originalPreview && assignment != null) {
                        slotYear = assignment.getYear();
                        slotTerm = assignment.getTerm();
                    }

                    if (slotYear != targetYear || slotTerm != targetTerm) {
                        continue;
                    }

                    if (originalPreview && !slot.getEligibleCourses().isEmpty()) {

                        displayedUnits += slot.getEligibleCourses()
                            .get(0).getCourseUnits();

                    } else if (assignment != null) {

                        displayedUnits += assignment.getCountedUnits();
                    }

                    String assignedText = assignment == null
                        ? "Select GE"
                        : assignment.getCourse().getCourseCode()
                            + " | " + assignment.getCountedUnits();

                    Button slotButton = new Button(
                        slot.getSlotCode() + " | " + assignedText
                    );

                    slotButton.setMaxWidth(Double.MAX_VALUE);
                    slotButton.setMinHeight(34);
                    slotButton.setWrapText(true);

                    String slotStyle =
                        "-fx-font-family: 'Arial';"
                        + "-fx-font-size: 12px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-alignment: CENTER_LEFT;"
                        + "-fx-padding: 9 10 9 10;";

                    if (originalPreview) {

                        slotButton.setStyle(
                            "-fx-background-color: #f1f2f2;"
                            + "-fx-text-fill: #222222;"
                            + slotStyle
                        );

                        slotButton.setDisable(true);

                    } else {

                        String background = "#f1f2f2";
                        String textColor = "#222222";

                        if (assignment != null) {

                            if (plan.hasInvalidRequisiteRelationship(assignment)) {
                                background = "#b3261e";
                                textColor = "white";

                            } else if (assignment.getStatus() == CourseStatus.TAKING) {
                                background = "#2563a6";
                                textColor = "white";

                            } else if (assignment.getStatus() == CourseStatus.COMPLETED) {
                                background = "#21804b";
                                textColor = "white";
                            }
                        }

                        String highlightStyle = slot == selectedFlexibleSlot
                            ? "-fx-border-color: #d97706;"
                                + "-fx-border-width: 2;"
                                + "-fx-border-radius: 6;"
                            : "";

                        slotButton.setStyle(
                            "-fx-background-color: " + background + ";"
                            + "-fx-text-fill: " + textColor + ";"
                            + slotStyle
                            + highlightStyle
                        );

                        slotButton.setOnAction(event ->
                            showFlexibleSlotDetails(slot)
                        );

                        if (assignment != null) {

                            slotButton.setOnDragDetected(event -> {

                                Dragboard dragboard =
                                    slotButton.startDragAndDrop(TransferMode.MOVE);

                                ClipboardContent content = new ClipboardContent();

                                content.putString(
                                    assignment.getCourse().getCourseCode()
                                );

                                dragboard.setContent(content);
                                event.consume();
                            });
                        }
                    }

                    column.getChildren().add(slotButton);
                }

                // ---------- Regular and custom courses ----------

                for (AnnotatedCourseModel ac : plan.getCourses()) {

                    // Assigned GE courses are displayed inside their LCC cards.
                    if (ac.fulfillsFlexibleSlot()) {
                        continue;
                    }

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

                    boolean customCourse =
                        course instanceof CustomCourseModel;

                    displayedUnits += ac.getCountedUnits();

                    boolean invalid = !originalPreview
                        && plan.hasInvalidRequisiteRelationship(ac);

                    String buttonText = course.getCourseCode()
                        + " | " + ac.getCountedUnits()
                        + (customCourse ? " | User-added" : "");

                    Button courseButton = new Button(buttonText);

                    courseButton.setMaxWidth(Double.MAX_VALUE);
                    courseButton.setMinHeight(34);
                    courseButton.setWrapText(true);

                    String background = "#f1f2f2";
                    String textColor = "#222222";

                    if (invalid) {
                        background = "#b3261e";
                        textColor = "white";

                    } else if (ac.getStatus() == CourseStatus.TAKING) {
                        background = "#2563a6";
                        textColor = "white";

                    } else if (ac.getStatus() == CourseStatus.COMPLETED) {
                        background = "#21804b";
                        textColor = "white";
                    }

                    String highlightStyle = "";

                    if (ac == selectedCourse) {

                        highlightStyle =
                            "-fx-border-color: #d97706;"
                            + "-fx-border-width: 2;"
                            + "-fx-border-radius: 6;";

                    } else if (prerequisiteCourses.contains(ac)
                            || dependentCourses.contains(ac)) {

                        highlightStyle =
                            "-fx-border-color: #2563a6;"
                            + "-fx-border-width: 2;"
                            + "-fx-border-radius: 6;";
                    }

                    String customStyle = customCourse
                        ? "-fx-border-style: segments(6, 4);"
                            + "-fx-border-color: #555555;"
                        : "";

                    courseButton.setStyle(
                        "-fx-background-color: " + background + ";"
                        + "-fx-text-fill: " + textColor + ";"
                        + "-fx-font-family: 'Arial';"
                        + "-fx-font-size: 12px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-alignment: CENTER_LEFT;"
                        + "-fx-padding: 9 10 9 10;"
                        + customStyle
                        + highlightStyle
                    );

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

                    } else {

                        courseButton.setDisable(true);
                    }

                    column.getChildren().add(courseButton);
                }

                // ---------- Term total ----------

                Region spacer = new Region();
                VBox.setVgrow(spacer, Priority.ALWAYS);

                Label unitsLabel = new Label(
                    "Total: " + displayedUnits + " units"
                );

                unitsLabel.setStyle(
                    "-fx-font-size: 11px;"
                    + "-fx-font-weight: bold;"
                );

                column.getChildren().add(spacer);
                column.getChildren().add(new Separator());
                column.getChildren().add(unitsLabel);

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
        selectedFlexibleSlot = null;

        flexibleCourseHeadingLabel.setVisible(false);
        flexibleCourseHeadingLabel.setManaged(false);
        flexibleCourseComboBox.setVisible(false);
        flexibleCourseComboBox.setManaged(false);

        courseStatusComboBox.getItems().setAll(CourseStatus.values());

        detailsTitleLabel.setText(
            ac.getCourse() instanceof CustomCourseModel
                ? "User-added Course"
                : "Course Details"
        );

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

        if (course instanceof CustomCourseModel) {

            prerequisitesLabel.setText(
                "No official prerequisite data is available "
                + "for user-added courses."
            );

        } else {

            prerequisitesLabel.setText(
                course.getRequisites().isEmpty()
                    ? "None"
                    : "Prerequisites available"
            );
        }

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
        updateCourseActionButtons();
    }

    private void showFlexibleSlotDetails(FlexibleCourseSlotModel slot) {

        if (originalPreview || slot == null) {
            return;
        }

        selectedCourse = null;
        selectedFlexibleSlot = slot;
        termSelected = false;

        flexibleCourseHeadingLabel.setVisible(false);
        flexibleCourseHeadingLabel.setManaged(false);
        flexibleCourseComboBox.setVisible(false);
        flexibleCourseComboBox.setManaged(false);

        courseStatusComboBox.getItems().setAll(CourseStatus.values());

        detailsTitleLabel.setText("Flexible GE Slot");

        courseCodeHeadingLabel.setText("Slot Code");
        courseCodeLabel.setText(slot.getSlotCode());

        courseNameHeadingLabel.setText("Requirement");
        courseNameLabel.setText(slot.getSlotTitle());

        unitsHeadingLabel.setText("Units");

        AnnotatedCourseModel currentAssignment =
            plan.findCourseForFlexibleSlot(slot.getSlotCode());

        courseUnitsLabel.setText(
            currentAssignment == null
                ? "Not yet fulfilled"
                : currentAssignment.getCountedUnits() + " units"
        );

        statusHeadingLabel.setText("Course Status");

        prerequisitesHeadingLabel.setVisible(true);
        prerequisitesHeadingLabel.setManaged(true);
        prerequisitesLabel.setVisible(true);
        prerequisitesLabel.setManaged(true);

        prerequisitesLabel.setText(
            "Choose an eligible GE course below. "
            + "You can move the assigned course to another term."
        );

        // Show the separate GE selector.
        flexibleCourseHeadingLabel.setVisible(true);
        flexibleCourseHeadingLabel.setManaged(true);
        flexibleCourseComboBox.setVisible(true);
        flexibleCourseComboBox.setManaged(true);

        updatingStatusControl = true;

        flexibleCourseComboBox.getItems().clear();

        for (CourseModel eligibleCourse : slot.getEligibleCourses()) {

            boolean alreadyUsedElsewhere = false;

            for (AnnotatedCourseModel ac : plan.getCourses()) {

                if (ac.getCourse().getCourseCode().equalsIgnoreCase(
                        eligibleCourse.getCourseCode())
                        && !slot.getSlotCode().equals(
                            ac.getFlexibleSlotCode())) {

                    alreadyUsedElsewhere = true;
                    break;
                }
            }

            if (!alreadyUsedElsewhere) {
                flexibleCourseComboBox.getItems().add(eligibleCourse);
            }
        }

        flexibleCourseComboBox.setConverter(
            new javafx.util.StringConverter<CourseModel>() {

                @Override
                public String toString(CourseModel course) {
                    return course == null
                        ? ""
                        : course.getCourseCode()
                            + " - " + course.getCourseTitle();
                }

                @Override
                public CourseModel fromString(String value) {
                    return null;
                }
            }
        );

        flexibleCourseComboBox.setValue(
            currentAssignment == null
                ? null
                : currentAssignment.getCourse()
        );

        // The status dropdown always contains statuses, never GE choices.
        courseStatusComboBox.getItems().setAll(CourseStatus.values());

        courseStatusComboBox.setValue(
            currentAssignment == null
                ? null
                : currentAssignment.getStatus()
        );

        courseStatusComboBox.setPromptText(
            currentAssignment == null
                ? "Select a GE first"
                : "Select status"
        );

        updatingStatusControl = false;

        validationLabel.setText(
            currentAssignment == null
                ? "This LCC slot has not been fulfilled."
                : "Currently assigned: "
                    + currentAssignment.getCourse().getCourseCode()
        );

        updateResetButton();
        updateCourseActionButtons();
        loadCourses();
    }

    // ---------- Clear selection ----------

    private void clearSelection() {

        if (originalPreview) {
            return;
        }

        selectedCourse = null;
        selectedFlexibleSlot = null;
        termSelected = false;

        flexibleCourseHeadingLabel.setVisible(false);
        flexibleCourseHeadingLabel.setManaged(false);
        flexibleCourseComboBox.setVisible(false);
        flexibleCourseComboBox.setManaged(false);

        courseStatusComboBox.getItems().setAll(CourseStatus.values());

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
        updateCourseActionButtons();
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

    // ---------- Term details ----------

    private void showTermDetails(int year, int term) {

        if (originalPreview || plan == null) {
            return;
        }

        termSelected = true;
        selectedYear = year;
        selectedTerm = term;

        selectedCourse = null;
        selectedFlexibleSlot = null;

        flexibleCourseHeadingLabel.setVisible(false);
        flexibleCourseHeadingLabel.setManaged(false);
        flexibleCourseComboBox.setVisible(false);
        flexibleCourseComboBox.setManaged(false);

        detailsTitleLabel.setText("Term Details");

        courseCodeHeadingLabel.setText("Selected Term");
        courseCodeLabel.setText("Year " + year + ", Term " + term);

        courseNameHeadingLabel.setText("Courses");

        List<AnnotatedCourseModel> termCourses = new ArrayList<>();
        StringBuilder courseNames = new StringBuilder();
        int totalTermUnits = 0;

        for (AnnotatedCourseModel ac : plan.getCourses()) {

            if (ac.getYear() == year && ac.getTerm() == term) {

                termCourses.add(ac);
                totalTermUnits += ac.getCountedUnits();

                if (courseNames.length() > 0) {
                    courseNames.append("\n");
                }

                courseNames.append(ac.getCourse().getCourseCode());
            }
        }

        courseNameLabel.setText(
            courseNames.length() == 0
                ? "No courses in this term."
                : courseNames.toString()
        );

        unitsHeadingLabel.setText("Total Units");
        courseUnitsLabel.setText(totalTermUnits + " units");

        statusHeadingLabel.setText("Set Course Status");

        prerequisitesHeadingLabel.setVisible(false);
        prerequisitesHeadingLabel.setManaged(false);
        prerequisitesLabel.setVisible(false);
        prerequisitesLabel.setManaged(false);

        courseStatusComboBox.setDisable(termCourses.isEmpty());

        updateTermStatusDropdown(termCourses);

        validationLabel.setText(
            termCourses.isEmpty()
                ? "There are no courses in this term."
                : "Changing the status will apply it to all courses in this term."
        );

        updateResetButton();
        updateCourseActionButtons();

        loadCourses();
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
        updateCourseActionButtons();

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
        updateCourseActionButtons();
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
        updateCourseActionButtons();

        if (termSelected) {
            showTermDetails(selectedYear, selectedTerm);
            return;
        }

        if (selectedFlexibleSlot != null) {

            FlexibleCourseSlotModel slot =
                plan.findFlexibleSlot(selectedFlexibleSlot.getSlotCode());

            if (slot != null) {
                showFlexibleSlotDetails(slot);
            } else {
                clearSelection();
            }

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
