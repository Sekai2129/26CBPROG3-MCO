package com.anny.sql;

import com.anny.data.Database;
import com.anny.model.FlowchartModel;
import com.anny.model.ProgramModel;

public class CurriculumLoaderTest {

    public static void main(String[] args) throws Exception {

        Database database = new Database(false);

        CurriculumLoader loader = new CurriculumLoader();
        loader.loadCurriculum(database);

        System.out.println("Curriculum loaded successfully!");
        System.out.println("Programs: " + database.getAllPrograms().size());
        System.out.println("Courses: " + database.getTotalCourseCount());

        for (ProgramModel program : database.getAllPrograms()) {

            FlowchartModel flowchart =
                    database.findFlowchartByProgram(
                            program.getProgramID()
                    );

            if (flowchart == null) {
                System.out.println(
                        "Program ID " + program.getProgramID()
                                + ": No flowchart found."
                );
            } else {
                System.out.println(
                        "Program ID " + program.getProgramID()
                                + " | Flowchart ID: "
                                + flowchart.getFlowchartID()
                                + " | Fixed courses: "
                                + flowchart.getDefaultCourses().size()
                                + " | Total units: "
                                + flowchart.getTotalUnits()
                );
            }
        }
    }
}
