package com.anny;

import com.anny.model.ProgramModel;
import com.anny.data.Database;
import com.anny.service.LoginController;
import com.anny.service.StudentController;
import com.anny.service.AnnotatedFlowchartController;
import com.anny.data.DatabaseStorage;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import com.anny.sql.CurriculumLoader;
import java.sql.SQLException;

import java.io.IOException;

import com.anny.sql.StudentRepository;
import com.anny.sql.AnnotatedFlowchartRepository;

public class App extends Application {

    private static Stage primaryStage;
    private static String selectedProgram;
    private static ProgramModel selectedProgramModel;

    // Shared backend instances
    private static Database database;
    private static LoginController loginController;
    private static StudentController studentController;
    private static AnnotatedFlowchartController flowchartController;
    private static DatabaseStorage databaseStorage;

    @Override
    public void start(Stage stage) throws IOException {

        primaryStage = stage;

        database = new Database(false);
        databaseStorage = new DatabaseStorage();

        boolean sqlLoaded = false;

        try {
            // Load the official curriculum.
            CurriculumLoader curriculumLoader = new CurriculumLoader();
            curriculumLoader.loadCurriculum(database);

            // Load student accounts from MySQL.
            com.anny.sql.StudentRepository studentRepository =
                    new com.anny.sql.StudentRepository();

            database.replaceStudents(studentRepository.findAll());

            // Load annotated plans after their students and curriculum.
            com.anny.sql.AnnotatedFlowchartRepository planRepository =
                    new com.anny.sql.AnnotatedFlowchartRepository();

            planRepository.loadPlans(database);

            sqlLoaded = true;

            System.out.println("Curriculum, students, and plans loaded from MySQL.");

        } catch (SQLException e) {
            System.err.println("Could not load application data from MySQL.");
            System.err.println("Falling back to local storage.");
            e.printStackTrace();

            // Restore the built-in curriculum and local saved data.
            database = new Database();
            databaseStorage.load(database);
        }

        // Initialize the service controllers.
        loginController = new LoginController(database);
        studentController = new StudentController(database, databaseStorage);
        flowchartController = new AnnotatedFlowchartController(database, databaseStorage);

        showPage("login.fxml");

        primaryStage.setTitle("Anny - Course Flowchart Annotator");
        primaryStage.show();
    }

    public static void showPage(String fileName) throws IOException {

        FXMLLoader loader = new FXMLLoader(
            App.class.getResource("/com/anny/" + fileName)
        );

        Parent root = loader.load();

        Scene scene = new Scene(root, 1440, 850);

        primaryStage.setScene(scene);
    }

    // Shared backend access
    public static Database getDatabase() {
        return database;
    }

    public static DatabaseStorage getDatabaseStorage() {
        return databaseStorage;
    }

    public static LoginController getLoginController() {
        return loginController;
    }

    public static StudentController getStudentController() {
        return studentController;
    }

    public static AnnotatedFlowchartController getFlowchartController() {
        return flowchartController;
    }

    // Selected program
    public static void setSelectedProgram(ProgramModel program) {
        selectedProgramModel = program;

        if (program != null) {
            selectedProgram = program.getProgramName()
                + " (" + program.getProgramCode() + ")";
        } else {
            selectedProgram = null;
        }
    }
    
public static ProgramModel getSelectedProgramModel() {
    return selectedProgramModel;
}

public static String getSelectedProgram() {
    return selectedProgram;
}

    public static void main(String[] args) {
        launch(args);
    }
}