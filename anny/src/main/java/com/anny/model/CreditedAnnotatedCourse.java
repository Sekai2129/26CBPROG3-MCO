package com.anny.model;

/**
 * A course credited from a previous program (for shiftees)
 * It stays in the plan as history but does NOT count toward the new program's units
 */

public class CreditedAnnotatedCourse extends AnnotatedCourseModel {

    private final String creditedFrom;     // attribute that only this type has

    public CreditedAnnotatedCourse(int annotatedCourseID, CourseModel course,
                                   int year, int term, String creditedFrom) {
        // A credited course is always already completed.
        super(annotatedCourseID, course, year, term, CourseStatus.COMPLETED);
        if (creditedFrom == null || creditedFrom.isBlank()) {
            throw new IllegalArgumentException("Say which course or program this was credited from.");
        }
        this.creditedFrom = creditedFrom;
    }

    public String getCreditedFrom() {
        return creditedFrom;
    }

    @Override
    public int getCountedUnits() {
        return 0;
    }

    @Override
    public String getTypeLabel() {
        return "Credited";
    }

    @Override
    public String getText() {
        return super.getText() + " credited from " + creditedFrom;
    }
}