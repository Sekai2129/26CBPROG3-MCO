package com.anny.data;

import com.anny.model.*;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;

public class DatabaseStorage {

    private static final Path DIRECTORY = Path.of(
            System.getProperty("user.home"), ".anny"
    );

    private static final Path FILE = DIRECTORY.resolve("anny-data.dat");
    private static final Path TEMP_FILE = DIRECTORY.resolve("anny-data.tmp");

    private static final int FILE_VERSION = 2;

    public void save(Database db) throws IOException {

        Files.createDirectories(DIRECTORY);

        try (DataOutputStream out = new DataOutputStream(
                Files.newOutputStream(TEMP_FILE))) {

            out.writeInt(FILE_VERSION);

            // Save students
            out.writeInt(db.getAllStudents().size());

            for (StudentModel student : db.getAllStudents()) {
                out.writeInt(student.getStudentID());
                out.writeUTF(student.getUniversityID());
                out.writeInt(student.getProgram().getProgramID());
                out.writeUTF(student.getStudentName());
                out.writeUTF(student.getStudentEmail());
                out.writeUTF(student.getPasswordForStorage());
                out.writeInt(student.getStudentYear());
                out.writeInt(student.getStudentTerm());

                if (student instanceof NormalStudent normal) {
                    out.writeByte(1);
                    writeNullableString(out, normal.getBlockSection());

                } else if (student instanceof IrregularStudent irregular) {
                    out.writeByte(2);
                    out.writeInt(irregular.getUnitOverloadAllowance());

                } else if (student instanceof ShifteeStudent shiftee) {
                    out.writeByte(3);
                    out.writeInt(shiftee.getPreviousProgram().getProgramID());
                }
            }

            // Save plans
            out.writeInt(db.getAllPlans().size());

            for (AnnotatedFlowchartModel plan : db.getAllPlans()) {
                out.writeInt(plan.getAnnotatedFlowchartID());
                out.writeInt(plan.getStudent().getStudentID());
                out.writeUTF(plan.getAnnotatedName());
                out.writeBoolean(plan.isAnnotatedSaved());
                out.writeInt(plan.getAnnotatedExtraYears());
                out.writeUTF(plan.getAnnotatedUpdatedAt().toString());

                // Save courses in the plan
                out.writeInt(plan.getCourses().size());

                for (AnnotatedCourseModel course : plan.getCourses()) {
                    out.writeInt(course.getAnnotatedCourseID());
                    out.writeUTF(course.getCourse().getCourseCode());
                    out.writeInt(course.getYear());
                    out.writeInt(course.getTerm());
                    out.writeUTF(course.getStatus().name());
                    writeNullableString(out, course.getFlexibleSlotCode());

                    if (course instanceof RegularAnnotatedCourse regular) {
                        out.writeByte(1);
                        out.writeInt(regular.getRetakeCount());

                    } else if (course instanceof CreditedAnnotatedCourse credited) {
                        out.writeByte(2);
                        out.writeUTF(credited.getCreditedFrom());
                    }
                }
            }
        }

        try {
            Files.move(
                    TEMP_FILE,
                    FILE,
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE
            );
        } catch (java.nio.file.AtomicMoveNotSupportedException e) {
            Files.move(
                    TEMP_FILE,
                    FILE,
                    StandardCopyOption.REPLACE_EXISTING
            );
        }
    }

    public void load(Database db) throws IOException {

        if (!Files.exists(FILE)) {
            return;
        }

        try (DataInputStream in = new DataInputStream(
                Files.newInputStream(FILE))) {

            int version = in.readInt();

            if (version < 1 || version > FILE_VERSION) {
                throw new IOException("Unsupported Anny data file version.");
            }

            // Restore students
            int studentCount = in.readInt();

            for (int i = 0; i < studentCount; i++) {
                int studentID = in.readInt();

                String universityID = "";
                if (version >= 2) {
                    universityID = in.readUTF();
                }

                int programID = in.readInt();
                String name = in.readUTF();
                String email = in.readUTF();
                String password = in.readUTF();
                int year = in.readInt();
                int term = in.readInt();
                int studentType = in.readByte();

                ProgramModel program = db.findProgram(programID);

                if (program == null) {
                    throw new IOException("Saved student program was not found.");
                }

                StudentModel student;

                if (studentType == 1) {
                    String blockSection = readNullableString(in);

                    student = new NormalStudent(
                            studentID, program, name, email, password,
                            year, term, blockSection
                    );

                } else if (studentType == 2) {
                    int allowance = in.readInt();

                    student = new IrregularStudent(
                            studentID, program, name, email, password,
                            year, term, allowance
                    );

                } else if (studentType == 3) {
                    int previousProgramID = in.readInt();
                    ProgramModel previousProgram = db.findProgram(previousProgramID);

                    if (previousProgram == null) {
                        throw new IOException("Saved previous program was not found.");
                    }

                    student = new ShifteeStudent(
                            studentID, program, name, email, password,
                            year, term, previousProgram
                    );

                } else {
                    throw new IOException("Unknown saved student type.");
                }

                student.setUniversityID(universityID);
                db.restoreStudent(student);
            }

            // Restore plans
            int planCount = in.readInt();

            for (int i = 0; i < planCount; i++) {
                int planID = in.readInt();
                int studentID = in.readInt();
                String planName = in.readUTF();
                boolean saved = in.readBoolean();
                int extraYears = in.readInt();
                LocalDateTime updatedAt = LocalDateTime.parse(in.readUTF());

                StudentModel student = db.findStudent(studentID);

                if (student == null) {
                    throw new IOException("Saved plan's student was not found.");
                }

                FlowchartModel flowchart = db.findFlowchartByProgram(
                        student.getProgram().getProgramID()
                );

                if (flowchart == null) {
                    throw new IOException("Saved plan's official flowchart was not found.");
                }

                AnnotatedFlowchartModel plan = new AnnotatedFlowchartModel(
                        planID, student, flowchart, planName
                );

                plan.setAnnotatedExtraYears(extraYears);

                int courseCount = in.readInt();

                for (int j = 0; j < courseCount; j++) {
                    int courseID = in.readInt();
                    String courseCode = in.readUTF();
                    int year = in.readInt();
                    int term = in.readInt();
                    CourseStatus status = CourseStatus.valueOf(in.readUTF());
                    String flexibleSlotCode = readNullableString(in);
                    int courseType = in.readByte();

                    CourseModel course = db.findCourse(courseCode);

                    if (course == null) {
                        throw new IOException(
                                "Saved course was not found: " + courseCode
                        );
                    }

                    if (courseType == 1) {
                        int retakeCount = in.readInt();

                        RegularAnnotatedCourse regular =
                                new RegularAnnotatedCourse(
                                        courseID, course, year, term,
                                        status, flexibleSlotCode
                                );

                        for (int k = 0; k < retakeCount; k++) {
                            regular.recordRetake();
                        }

                        if (flexibleSlotCode != null) {
                            plan.addCourseForFlexibleSlot(regular);
                        } else {
                            plan.addCourse(regular);
                        }

                    } else if (courseType == 2) {
                        String creditedFrom = in.readUTF();

                        CreditedAnnotatedCourse credited =
                                new CreditedAnnotatedCourse(
                                        courseID, course, year, term,
                                        creditedFrom
                                );

                        plan.addCourse(credited);

                    } else {
                        throw new IOException("Unknown saved course type.");
                    }
                }

                // Restore the original saved state after adding all courses.
                plan.restoreSavedState(saved, updatedAt);

                db.restorePlan(plan);
            }
        }
    }

    private void writeNullableString(DataOutputStream out, String value)
            throws IOException {

        out.writeBoolean(value != null);

        if (value != null) {
            out.writeUTF(value);
        }
    }

    private String readNullableString(DataInputStream in)
            throws IOException {

        if (in.readBoolean()) {
            return in.readUTF();
        }

        return null;
    }
}
