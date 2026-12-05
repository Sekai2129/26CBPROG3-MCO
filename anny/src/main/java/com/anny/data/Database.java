
package com.anny.data;

import com.anny.model.*;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The in-memory database.
 * It owns the program, course, flowchart, student, and plan collections.
 */
public class Database {

    private final Map<Integer, ProgramModel> programs = new LinkedHashMap<>();
    private final Map<Integer, CourseModel> courses = new LinkedHashMap<>();
    private final Map<Integer, FlowchartModel> flowcharts = new LinkedHashMap<>();
    private final Map<Integer, StudentModel> students = new LinkedHashMap<>();
    private final Map<Integer, AnnotatedFlowchartModel> plans = new LinkedHashMap<>();

    private int nextStudentID = 1;
    private int nextPlanID = 1;
    private int nextAnnotatedCourseID = 1;

    public Database() {
        loadSeedData();
    }

    // ---------- Curriculum seed data ----------

    private void loadSeedData() {

        ProgramModel cs = new ProgramModel(
                1, "BSCS", "Bachelor of Science in Computer Science"
        );

        programs.put(cs.getProgramID(), cs);

        // Course directory
        CourseModel cbprog1 = addSeedCourse(1, "CBPROG1",
                "Logic Formulation and Introductory Programming", 3);
        CourseModel cbemc1 = addSeedCourse(2, "CBEMC-1",
                "CBL: Introduction to Computing and Digital Circuits", 3);
        CourseModel lbycbc1 = addSeedCourse(3, "LBYCBC1",
                "CBL: Introduction to Computing and Digital Circuits Laboratory", 2);
        CourseModel mth101a = addSeedCourse(4, "MTH101A",
                "Foundation Course in Mathematics", 5);
        CourseModel pe1crdo = addSeedCourse(5, "PE1CRDO",
                "Cardio Fitness", 2);
        CourseModel nstp101 = addSeedCourse(6, "NSTP101",
                "NSTP Orientation", 0);

        CourseModel cbprog2 = addSeedCourse(7, "CBPROG2",
                "Programming with Structured Data Types", 3);
        CourseModel cbemc2 = addSeedCourse(8, "CBEMC-2",
                "CBL: Introduction to Computer Networks", 3);
        CourseModel lbycbc2 = addSeedCourse(9, "LBYCBC2",
                "CBL: Introduction to Computer Networks Laboratory", 2);
        CourseModel cbdstru = addSeedCourse(10, "CBDSTRU",
                "Discrete Structures", 3);
        CourseModel cbinov1 = addSeedCourse(11, "CBINOV1",
                "Creativity and Design", 3);
        CourseModel cbartap = addSeedCourse(12, "CBARTAP",
                "Art Appreciation", 3);
        CourseModel pe2ftex = addSeedCourse(13, "PE2FTEX",
                "Functional Exercise", 2);
        CourseModel nstp01 = addSeedCourse(14, "NSTP-01",
                "National Service Training Program Phase 1", 0, 3);
        CourseModel lasare1 = addSeedCourse(15, "LASARE1",
                "Lasallian Recollection 1", 0);

        CourseModel cbemc3 = addSeedCourse(16, "CBEMC-3",
                "CBL: Electronics Fundamentals and Digital Design", 3);
        CourseModel lbycbc3 = addSeedCourse(17, "LBYCBC3",
                "CBL: Electronics Fundamentals and Digital Design Laboratory", 2);
        CourseModel cbdsalg = addSeedCourse(18, "CBDSALG",
                "CBL: Data Structures and Algorithms", 3);
        CourseModel csmath1 = addSeedCourse(19, "CSMATH1",
                "Differential Calculus for Computer Science Students", 3);
        CourseModel cbphysx = addSeedCourse(20, "CBPHYSX",
                "Physics for Electronics", 3);
        CourseModel cbstsoc = addSeedCourse(21, "CBSTSOC",
                "Science, Technology, and Society", 3);
        CourseModel sas1000 = addSeedCourse(22, "SAS1000",
                "Student Affairs Services 1000", 0);
        CourseModel nstp02 = addSeedCourse(23, "NSTP-02",
                "National Service Training Program Phase 2", 0, 3);

        CourseModel cbprog3 = addSeedCourse(24, "CBPROG3",
                "Object Oriented Programming", 3);
        CourseModel cbinfom = addSeedCourse(25, "CBINFOM",
                "Information Management", 3);
        CourseModel cbarchi = addSeedCourse(26, "CBARCHI",
                "Computer Architecture and Organization", 3);
        CourseModel cbintsy = addSeedCourse(27, "CBINTSY",
                "Introduction to Intelligent Systems", 3);
        CourseModel lcc03 = addSeedCourse(28, "LCC..03",
                "Lasallian Core Curriculum 3", 3);
        CourseModel pethree = addSeedCourse(29, "PETHREE",
                "Generic Code for PE", 2);

        CourseModel cbcloud = addSeedCourse(30, "CBCLOUD",
                "Cloud Computing", 3);
        CourseModel cbworld = addSeedCourse(31, "CBWORLD",
                "The Contemporary World", 3);
        CourseModel stmath = addSeedCourse(32, "ST-MATH",
                "Integral Calculus for Computer Science Students", 3);
        CourseModel cbemc4 = addSeedCourse(33, "CBEMC-4",
                "Multi-agents", 3);
        CourseModel cbinov2 = addSeedCourse(34, "CBINOV2",
                "Great Designers and Ideas", 3);
        CourseModel pedfour = addSeedCourse(35, "PEDFOUR",
                "Generic Code for PE", 2);
        CourseModel lclsone = addSeedCourse(36, "LCLSONE",
                "Lasallian Studies 1", 0, 1);
        CourseModel lasare2 = addSeedCourse(37, "LASARE2",
                "Lasallian Recollection 2", 0);

        CourseModel cbopesy = addSeedCourse(38, "CBOPESY",
                "Introduction to Operating Systems", 3);
        CourseModel cbalgcm = addSeedCourse(39, "CBALGCM",
                "Algorithms and Complexity", 3);
        CourseModel stt101a = addSeedCourse(40, "STT101A",
                "Foundation Course in Statistics", 3);
        CourseModel cbemc5 = addSeedCourse(41, "CBEMC-5",
                "Embodied Agents", 3);
        CourseModel cbpcomm = addSeedCourse(42, "CBPCOMM",
                "Purposive Communication", 3);
        CourseModel lcc06 = addSeedCourse(43, "LCC..06",
                "Lasallian Core Curriculum 6", 3);
        CourseModel sas2000 = addSeedCourse(44, "SAS2000",
                "Student Affairs Services 2000", 0);

        CourseModel cbapdev = addSeedCourse(45, "CBAPDEV",
                "Web Application Development", 3);
        CourseModel cbethic = addSeedCourse(46, "CBETHIC",
                "Ethics", 3);
        CourseModel cbinov3 = addSeedCourse(47, "CBINOV3",
                "Human-machine Interaction", 3);
        CourseModel lcc08 = addSeedCourse(48, "LCC..08",
                "Lasallian Core Curriculum 8", 3);
        CourseModel csmath2 = addSeedCourse(49, "CSMATH2",
                "Linear Algebra for Computer Science Students", 3);
        CourseModel cbelec1 = addSeedCourse(50, "CBELEC1",
                "CS Elective 1", 3);
        CourseModel sas3000 = addSeedCourse(51, "SAS3000",
                "Student Affairs Services 3000", 0);
        CourseModel lclstwo = addSeedCourse(52, "LCLSTWO",
                "Lasallian Studies 2", 0, 1);
        CourseModel lasare3 = addSeedCourse(53, "LASARE3",
                "Lasallian Recollection 3", 0);

        CourseModel cbsweg1 = addSeedCourse(54, "CBSWEG1",
                "Software Engineering", 3);
        CourseModel cbasean = addSeedCourse(55, "CBASEAN",
                "The Filipino and ASEAN", 3);
        CourseModel cbinov4 = addSeedCourse(56, "CBINOV4",
                "Business Innovations", 3);
        CourseModel cbresme = addSeedCourse(57, "CBRESME",
                "CS Research Methods", 3);
        CourseModel cbelec2 = addSeedCourse(58, "CBELEC2",
                "CS Elective 2", 3);

        CourseModel cbsecdv = addSeedCourse(59, "CBSECDV",
                "Secure Web Development", 3);
        CourseModel cbsweg2 = addSeedCourse(60, "CBSWEG2",
                "Advanced Software Engineering", 3);
        CourseModel cbdatsi = addSeedCourse(61, "CBDATSI",
                "Data Science", 3);
        CourseModel cbadvai = addSeedCourse(62, "CBADVAI",
                "Advanced Intelligent Systems", 3);
        CourseModel thscb1 = addSeedCourse(63, "THS-CB1",
                "Thesis in Computer Science 1", 2);

        CourseModel thscb2 = addSeedCourse(64, "THS-CB2",
                "Thesis in Computer Science 2", 2);
        CourseModel lcc10 = addSeedCourse(65, "LCC..10",
                "Lasallian Core Curriculum 10", 3);
        CourseModel lcc11 = addSeedCourse(66, "LCC..11",
                "Lasallian Core Curriculum 11", 3);
        CourseModel lcc12 = addSeedCourse(67, "LCC..12",
                "Lasallian Core Curriculum 12", 3);
        CourseModel cbelec3 = addSeedCourse(68, "CBELEC3",
                "CS Elective 3", 3);
        CourseModel cbdiscm = addSeedCourse(69, "CBDISCM",
                "Distributed Computing", 3);

        CourseModel thscb3 = addSeedCourse(70, "THS-CB3",
                "Thesis in Computer Science 3", 2);
        CourseModel lcc13 = addSeedCourse(71, "LCC..13",
                "Lasallian Core Curriculum 13", 3);
        CourseModel lcc14 = addSeedCourse(72, "LCC..14",
                "Lasallian Core Curriculum 14", 3);
        CourseModel lcc15 = addSeedCourse(73, "LCC..15",
                "Lasallian Core Curriculum 15", 3);
        CourseModel cbselec = addSeedCourse(74, "CBSELEC",
                "CS Free Elective", 3);
        CourseModel lclstri = addSeedCourse(75, "LCLSTRI",
                "Lasallian Studies 3", 0, 1);
        CourseModel prccss = addSeedCourse(76, "PRC-CSS",
                "Practicum for CS Students", 3);

        // Flowchart: Program Flowchart ID 125, AY 2025-2029
        FlowchartModel flowchart = new FlowchartModel(
                125, cs.getProgramID(), 2025, 184
        );

        // Year 1, Term 1
        flowchart.addCourse(cbprog1, 1, 1);
        flowchart.addCourse(cbemc1, 1, 1);
        flowchart.addCourse(lbycbc1, 1, 1);
        flowchart.addCourse(mth101a, 1, 1);
        flowchart.addCourse(pe1crdo, 1, 1);
        flowchart.addCourse(nstp101, 1, 1);

        // Year 1, Term 2
        flowchart.addCourse(cbprog2, 1, 2);
        flowchart.addCourse(cbemc2, 1, 2);
        flowchart.addCourse(lbycbc2, 1, 2);
        flowchart.addCourse(cbdstru, 1, 2);
        flowchart.addCourse(cbinov1, 1, 2);
        flowchart.addCourse(cbartap, 1, 2);
        flowchart.addCourse(pe2ftex, 1, 2);
        flowchart.addCourse(nstp01, 1, 2);
        flowchart.addCourse(lasare1, 1, 2);

        // Year 1, Term 3
        flowchart.addCourse(cbemc3, 1, 3);
        flowchart.addCourse(lbycbc3, 1, 3);
        flowchart.addCourse(cbdsalg, 1, 3);
        flowchart.addCourse(csmath1, 1, 3);
        flowchart.addCourse(cbphysx, 1, 3);
        flowchart.addCourse(cbstsoc, 1, 3);
        flowchart.addCourse(sas1000, 1, 3);
        flowchart.addCourse(nstp02, 1, 3);

        // Year 2, Term 1
        flowchart.addCourse(cbprog3, 2, 1);
        flowchart.addCourse(cbinfom, 2, 1);
        flowchart.addCourse(cbarchi, 2, 1);
        flowchart.addCourse(cbintsy, 2, 1);
        flowchart.addCourse(lcc03, 2, 1);
        flowchart.addCourse(pethree, 2, 1);

        // Year 2, Term 2
        flowchart.addCourse(cbcloud, 2, 2);
        flowchart.addCourse(cbworld, 2, 2);
        flowchart.addCourse(stmath, 2, 2);
        flowchart.addCourse(cbemc4, 2, 2);
        flowchart.addCourse(cbinov2, 2, 2);
        flowchart.addCourse(pedfour, 2, 2);
        flowchart.addCourse(lclsone, 2, 2);
        flowchart.addCourse(lasare2, 2, 2);

        // Year 2, Term 3
        flowchart.addCourse(cbopesy, 2, 3);
        flowchart.addCourse(cbalgcm, 2, 3);
        flowchart.addCourse(stt101a, 2, 3);
        flowchart.addCourse(cbemc5, 2, 3);
        flowchart.addCourse(cbpcomm, 2, 3);
        flowchart.addCourse(lcc06, 2, 3);
        flowchart.addCourse(sas2000, 2, 3);

        // Year 3, Term 1
        flowchart.addCourse(cbapdev, 3, 1);
        flowchart.addCourse(cbethic, 3, 1);
        flowchart.addCourse(cbinov3, 3, 1);
        flowchart.addCourse(lcc08, 3, 1);
        flowchart.addCourse(csmath2, 3, 1);
        flowchart.addCourse(cbelec1, 3, 1);
        flowchart.addCourse(sas3000, 3, 1);
        flowchart.addCourse(lclstwo, 3, 1);
        flowchart.addCourse(lasare3, 3, 1);

        // Year 3, Term 2
        flowchart.addCourse(cbsweg1, 3, 2);
        flowchart.addCourse(cbasean, 3, 2);
        flowchart.addCourse(cbinov4, 3, 2);
        flowchart.addCourse(cbresme, 3, 2);
        flowchart.addCourse(cbelec2, 3, 2);

        // Year 3, Term 3
        flowchart.addCourse(cbsecdv, 3, 3);
        flowchart.addCourse(cbsweg2, 3, 3);
        flowchart.addCourse(cbdatsi, 3, 3);
        flowchart.addCourse(cbadvai, 3, 3);
        flowchart.addCourse(thscb1, 3, 3);

        // Year 4, Term 1
        flowchart.addCourse(thscb2, 4, 1);
        flowchart.addCourse(lcc10, 4, 1);
        flowchart.addCourse(lcc11, 4, 1);
        flowchart.addCourse(lcc12, 4, 1);
        flowchart.addCourse(cbelec3, 4, 1);
        flowchart.addCourse(cbdiscm, 4, 1);

        // Year 4, Term 2
        flowchart.addCourse(thscb3, 4, 2);
        flowchart.addCourse(lcc13, 4, 2);
        flowchart.addCourse(lcc14, 4, 2);
        flowchart.addCourse(lcc15, 4, 2);
        flowchart.addCourse(cbselec, 4, 2);
        flowchart.addCourse(lclstri, 4, 2);

        // Year 4, Term 3
        flowchart.addCourse(prccss, 4, 3);

        flowcharts.put(flowchart.getFlowchartID(), flowchart);

        // Sample student for testing
        StudentModel sample = new NormalStudent(
                nextStudentID(), cs, "Sample Student",
                "sample@dlsu.edu.ph", "password1", 1, 1, "SAMPLE"
        );

        students.put(sample.getStudentID(), sample);
    }

    private CourseModel addSeedCourse(
            int id, String code, String title, int academicUnits) {

        return addSeedCourse(id, code, title, academicUnits, 0);
    }

    private CourseModel addSeedCourse(
            int id, String code, String title,
            int academicUnits, int nonAcademicUnits) {

        CourseModel course = new CourseModel(
                id, code, title, academicUnits, nonAcademicUnits
        );

        courses.put(course.getCourseID(), course);
        return course;
    }

    // ---------- ID generators ----------

    public int nextStudentID() {
        return nextStudentID++;
    }

    public int nextPlanID() {
        return nextPlanID++;
    }

    public int nextAnnotatedCourseID() {
        return nextAnnotatedCourseID++;
    }

    // ---------- Programs ----------

    public ProgramModel findProgram(int programID) {
        return programs.get(programID);
    }

    public List<ProgramModel> getAllPrograms() {
        return new ArrayList<>(programs.values());
    }

    // ---------- Courses ----------

    public CourseModel findCourse(int courseID) {
        return courses.get(courseID);
    }

    public CourseModel findCourse(String courseCode) {
        if (courseCode == null) {
            return null;
        }

        for (CourseModel course : courses.values()) {
            if (course.getCourseCode().equalsIgnoreCase(courseCode.trim())) {
                return course;
            }
        }

        return null;
    }

    // ---------- Flowcharts ----------

    public FlowchartModel findFlowchartByProgram(int programID) {
        for (FlowchartModel flowchart : flowcharts.values()) {
            if (flowchart.getProgramID() == programID) {
                return flowchart;
            }
        }

        return null;
    }

    // ---------- Students ----------

    public void addStudent(StudentModel student) {
        students.put(student.getStudentID(), student);
    }

    public StudentModel findStudent(int studentID) {
        return students.get(studentID);
    }

    public StudentModel findStudentByEmail(String email) {
        if (email == null) {
            return null;
        }

        for (StudentModel student : students.values()) {
            if (student.getStudentEmail().equalsIgnoreCase(email.trim())) {
                return student;
            }
        }

        return null;
    }

    public List<StudentModel> getAllStudents() {
        return new ArrayList<>(students.values());
    }

    public boolean deleteStudent(int studentID) {
        if (findPlanByStudent(studentID) != null) {
            return false;
        }

        return students.remove(studentID) != null;
    }

    // ---------- Plans ----------

    public void addPlan(AnnotatedFlowchartModel plan) {
        plans.put(plan.getAnnotatedFlowchartID(), plan);
    }

    public AnnotatedFlowchartModel findPlanByStudent(int studentID) {
        for (AnnotatedFlowchartModel plan : plans.values()) {
            if (plan.getStudent().getStudentID() == studentID) {
                return plan;
            }
        }

        return null;
    }

    public List<AnnotatedFlowchartModel> getAllPlans() {
        return new ArrayList<>(plans.values());
    }

    public void deletePlanOf(int studentID) {
        plans.values().removeIf(
                plan -> plan.getStudent().getStudentID() == studentID
        );
    }

    // ---------- Curriculum totals for verification ----------

    public int getTotalCourseCount() {
        return courses.size();
    }

    public int getTotalAcademicUnits() {
        FlowchartModel flowchart = findFlowchartByProgram(1);
        return flowchart == null ? 0 : flowchart.getTotalUnits();
    }

    public int getTotalNonAcademicUnits() {
        int total = 0;

        for (FlowchartModel flowchart : flowcharts.values()) {
            for (FlowchartCourseModel flowchartCourse : flowchart.getDefaultCourses()) {
                total += flowchartCourse.getCourse().getNonAcademicUnits();
            }
        }

        System.out.println("Calculated non-academic units: " + total);
        return total;
    }
}
