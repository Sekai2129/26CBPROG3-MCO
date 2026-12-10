package com.anny.sql;

import com.anny.data.Database;
import com.anny.model.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;

public class AnnotatedFlowchartRepository {

    /**
     * Saves a complete annotated plan and all its courses.
     * The plan header and course records are saved together.
     */
    public void savePlan(AnnotatedFlowchartModel plan) throws SQLException {

        String checkSql = """
                SELECT annotated_flowchart_id
                FROM annotated_flowchart
                WHERE annotated_flowchart_id = ?
                """;

        String insertPlanSql = """
                INSERT INTO annotated_flowchart (
                    annotated_flowchart_id, student_id, flowchart_id,
                    annotated_name, annotated_saved,
                    annotated_extra_years, annotated_updated_at
                )
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        String updatePlanSql = """
                UPDATE annotated_flowchart
                SET annotated_name = ?,
                    annotated_saved = ?,
                    annotated_extra_years = ?,
                    annotated_updated_at = ?
                WHERE annotated_flowchart_id = ?
                """;

        String deleteCoursesSql = """
                DELETE FROM annotated_course
                WHERE annotated_flowchart_id = ?
                """;

        String insertCourseSql = """
                INSERT INTO annotated_course (
                    annotated_flowchart_id,
                    course_id,
                    ac_annotated_status,
                    ac_annotated_year,
                    ac_annotated_term,
                    ac_course_type,
                    ac_custom_course_id,
                    ac_custom_course_code,
                    ac_custom_course_title,
                    ac_custom_academic_units,
                    ac_custom_non_academic_units,
                    ac_credited_from,
                    ac_flexible_slot_code,
                    ac_retake_count
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {
                int planID = plan.getAnnotatedFlowchartID();

                boolean planExists;

                try (PreparedStatement check =
                             connection.prepareStatement(checkSql)) {

                    check.setInt(1, planID);

                    try (ResultSet result = check.executeQuery()) {
                        planExists = result.next();
                    }
                }

                if (planExists) {
                    try (PreparedStatement update =
                                 connection.prepareStatement(updatePlanSql)) {

                        update.setString(1, plan.getAnnotatedName());
                        update.setBoolean(2, plan.isAnnotatedSaved());
                        update.setInt(3, plan.getAnnotatedExtraYears());
                        update.setTimestamp(4,
                                Timestamp.valueOf(plan.getAnnotatedUpdatedAt()));
                        update.setInt(5, planID);

                        update.executeUpdate();
                    }

                } else {
                    try (PreparedStatement insert =
                                 connection.prepareStatement(insertPlanSql)) {

                        insert.setInt(1, planID);
                        insert.setInt(2, plan.getStudent().getStudentID());
                        insert.setInt(3, plan.getBaseFlowchart().getFlowchartID());
                        insert.setString(4, plan.getAnnotatedName());
                        insert.setBoolean(5, plan.isAnnotatedSaved());
                        insert.setInt(6, plan.getAnnotatedExtraYears());
                        insert.setTimestamp(7,
                                Timestamp.valueOf(plan.getAnnotatedUpdatedAt()));

                        insert.executeUpdate();
                    }
                }

                try (PreparedStatement delete =
                             connection.prepareStatement(deleteCoursesSql)) {

                    delete.setInt(1, planID);
                    delete.executeUpdate();
                }

                try (PreparedStatement insert =
                             connection.prepareStatement(insertCourseSql)) {

                    for (AnnotatedCourseModel annotated : plan.getCourses()) {

                        CourseModel course = annotated.getCourse();
                        boolean custom = course instanceof CustomCourseModel;
                        boolean credited =
                                annotated instanceof CreditedAnnotatedCourse;

                        insert.setInt(1, planID);

                        if (custom) {
                            insert.setNull(2, Types.INTEGER);
                        } else {
                            insert.setInt(2, course.getCourseID());
                        }

                        insert.setString(3, annotated.getStatus().name());
                        insert.setInt(4, annotated.getYear());
                        insert.setInt(5, annotated.getTerm());

                        String courseType = credited
                                ? "CREDITED"
                                : custom ? "CUSTOM" : "REGULAR";

                        insert.setString(6, courseType);

                        if (custom) {
                            insert.setInt(7, course.getCourseID());
                            insert.setString(8, course.getCourseCode());
                            insert.setString(9, course.getCourseTitle());
                            insert.setInt(10, course.getCourseUnits());
                            insert.setInt(11, course.getNonAcademicUnits());
                        } else {
                            insert.setNull(7, Types.INTEGER);
                            insert.setNull(8, Types.VARCHAR);
                            insert.setNull(9, Types.VARCHAR);
                            insert.setNull(10, Types.INTEGER);
                            insert.setNull(11, Types.INTEGER);
                        }

                        if (credited) {
                            CreditedAnnotatedCourse creditedCourse =
                                    (CreditedAnnotatedCourse) annotated;
                            insert.setString(12, creditedCourse.getCreditedFrom());
                        } else {
                            insert.setNull(12, Types.VARCHAR);
                        }

                        if (annotated.getFlexibleSlotCode() == null) {
                            insert.setNull(13, Types.VARCHAR);
                        } else {
                            insert.setString(13, annotated.getFlexibleSlotCode());
                        }

                        if (annotated instanceof RegularAnnotatedCourse regular) {
                            insert.setInt(14, regular.getRetakeCount());
                        } else {
                            insert.setInt(14, 0);
                        }

                        insert.addBatch();
                    }

                    insert.executeBatch();
                }

                connection.commit();

            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    /**
     * Loads all saved plans and their annotated courses into memory.
     */
    public void loadPlans(Database db) throws SQLException {

        String planSql = """
                SELECT annotated_flowchart_id, student_id,
                       flowchart_id, annotated_name, annotated_saved,
                       annotated_extra_years, annotated_updated_at
                FROM annotated_flowchart
                ORDER BY annotated_flowchart_id
                """;

        String courseSql = """
                SELECT ac_id, course_id, ac_annotated_status,
                       ac_annotated_year, ac_annotated_term,
                       ac_course_type, ac_custom_course_id,
                       ac_custom_course_code, ac_custom_course_title,
                       ac_custom_academic_units, ac_custom_non_academic_units,
                       ac_credited_from, ac_flexible_slot_code,
                       ac_retake_count
                FROM annotated_course
                WHERE annotated_flowchart_id = ?
                ORDER BY ac_id
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement plans =
                     connection.prepareStatement(planSql);
             ResultSet planResults = plans.executeQuery()) {

            while (planResults.next()) {

                int planID =
                        planResults.getInt("annotated_flowchart_id");

                int studentID = planResults.getInt("student_id");
                int flowchartID = planResults.getInt("flowchart_id");

                StudentModel student = db.findStudent(studentID);

                if (student == null) {
                    throw new SQLException(
                            "Student for saved plan " + planID + " was not found.");
                }

                FlowchartModel flowchart = db.findFlowchart(flowchartID);

                if (flowchart == null) {
                    throw new SQLException(
                            "Official flowchart for saved plan "
                                    + planID + " was not found.");
                }

                String name = planResults.getString("annotated_name");

                AnnotatedFlowchartModel plan =
                        new AnnotatedFlowchartModel(
                                planID, student, flowchart, name);

                plan.setAnnotatedExtraYears(
                        planResults.getInt("annotated_extra_years"));

                boolean saved = planResults.getBoolean("annotated_saved");

                Timestamp timestamp =
                        planResults.getTimestamp("annotated_updated_at");

                LocalDateTime updatedAt = timestamp == null
                        ? LocalDateTime.now()
                        : timestamp.toLocalDateTime();

                try (PreparedStatement courses =
                             connection.prepareStatement(courseSql)) {

                    courses.setInt(1, planID);

                    try (ResultSet courseResults = courses.executeQuery()) {

                        while (courseResults.next()) {

                            int annotatedID = courseResults.getInt("ac_id");
                            String statusText =
                                    courseResults.getString("ac_annotated_status");

                            CourseStatus status =
                                    CourseStatus.valueOf(statusText);

                            int year =
                                    courseResults.getInt("ac_annotated_year");

                            int term =
                                    courseResults.getInt("ac_annotated_term");

                            String type =
                                    courseResults.getString("ac_course_type");

                            String slotCode =
                                    courseResults.getString("ac_flexible_slot_code");

                            CourseModel course = loadCourse(
                                    courseResults, db);

                            AnnotatedCourseModel annotated;

                            if ("CREDITED".equalsIgnoreCase(type)) {

                                String creditedFrom =
                                        courseResults.getString("ac_credited_from");

                                annotated = new CreditedAnnotatedCourse(
                                        annotatedID, course, year, term,
                                        creditedFrom);

                            } else {

                                RegularAnnotatedCourse regular =
                                        new RegularAnnotatedCourse(
                                                annotatedID, course,
                                                year, term, status, slotCode);

                                int retakeCount =
                                        courseResults.getInt("ac_retake_count");

                                for (int i = 0; i < retakeCount; i++) {
                                    regular.recordRetake();
                                }

                                annotated = regular;
                            }

                            plan.restoreCourse(annotated);
                        }
                    }
                }

                plan.restoreSavedState(saved, updatedAt);
                db.restorePlan(plan);
            }
        }
    }

    private CourseModel loadCourse(
            ResultSet result, Database db) throws SQLException {

        int customID = result.getInt("ac_custom_course_id");
        boolean hasCustomID = !result.wasNull();

        if (hasCustomID) {
            String code = result.getString("ac_custom_course_code");
            String title = result.getString("ac_custom_course_title");
            int academicUnits =
                    result.getInt("ac_custom_academic_units");
            int nonAcademicUnits =
                    result.getInt("ac_custom_non_academic_units");

            CourseModel existing = db.findCourse(code);

            if (existing instanceof CustomCourseModel) {
                return existing;
            }

            if (existing != null) {
                throw new SQLException(
                        "Custom course code conflicts with an official course: "
                                + code);
            }

            CustomCourseModel custom = new CustomCourseModel(
                    customID, code, title,
                    academicUnits, nonAcademicUnits);

            db.restoreCustomCourse(custom);
            return custom;
        }

        int courseID = result.getInt("course_id");

        CourseModel course = db.findCourse(courseID);

        if (course == null) {
            throw new SQLException(
                    "Official course ID " + courseID + " was not found.");
        }

        return course;
    }
}