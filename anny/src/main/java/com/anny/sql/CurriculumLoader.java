package com.anny.sql;

import com.anny.data.Database;
import com.anny.model.FlowchartCourseModel;
import com.anny.model.FlowchartModel;
import com.anny.model.FlexibleCourseSlotModel;
import com.anny.model.ProgramModel;

import java.sql.SQLException;
import java.util.List;

public class CurriculumLoader {

    private final ProgramRepository programRepository;
    private final CourseRepository courseRepository;
    private final CourseRequisiteRepository requisiteRepository;
    private final FlowchartRepository flowchartRepository;
    private final FlowchartCourseRepository flowchartCourseRepository;
    private final FlexibleCourseSlotRepository flexibleSlotRepository;

    public CurriculumLoader() {
        programRepository = new ProgramRepository();
        courseRepository = new CourseRepository();
        requisiteRepository = new CourseRequisiteRepository();
        flowchartRepository = new FlowchartRepository();
        flowchartCourseRepository = new FlowchartCourseRepository();
        flexibleSlotRepository = new FlexibleCourseSlotRepository();
    }

    public void loadCurriculum(Database database) throws SQLException {

        if (database == null) {
            throw new IllegalArgumentException(
                    "Database cannot be null."
            );
        }

        // 1. Load verified programs
        List<ProgramModel> programs =
                programRepository.getVerifiedPrograms();

        for (ProgramModel program : programs) {
            database.addProgram(program);
        }

        // 2. Load all courses
        courseRepository.getAllCourses().forEach(database::addCourse);

        // 3. Load course requisites
        requisiteRepository.loadRequisites(database);

        // 4. Load verified flowcharts and their contents
        for (ProgramModel program : programs) {

            List<FlowchartModel> flowcharts =
                    flowchartRepository.getVerifiedFlowchartsForProgram(
                            program.getProgramID()
                    );

            for (FlowchartModel flowchart : flowcharts) {

                // Load fixed course placements
                List<FlowchartCourseModel> fixedCourses =
                        flowchartCourseRepository.getCoursesForFlowchart(
                                flowchart.getFlowchartID(),
                                database
                        );

                for (FlowchartCourseModel course : fixedCourses) {
                    flowchart.addCourse(
                            course.getCourse(),
                            course.getDefaultYear(),
                            course.getDefaultTerm()
                    );
                }

                // Load flexible course slots
                List<FlexibleCourseSlotModel> flexibleSlots =
                        flexibleSlotRepository.getSlotsForFlowchart(
                                flowchart.getFlowchartID(),
                                database
                        );

                for (FlexibleCourseSlotModel slot : flexibleSlots) {
                    flowchart.addFlexibleSlot(slot);
                }

                database.addFlowchart(flowchart);
            }
        }
    }
}
