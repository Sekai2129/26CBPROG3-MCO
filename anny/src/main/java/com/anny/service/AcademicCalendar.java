package com.anny.service;

import java.time.LocalDate;

public class AcademicCalendar {

    private static final LocalDate TERM_1_START =
            LocalDate.of(2026, 9, 7);
    private static final LocalDate TERM_1_END =
            LocalDate.of(2026, 12, 12);

    private static final LocalDate TERM_2_START =
            LocalDate.of(2027, 1, 7);
    private static final LocalDate TERM_2_END =
            LocalDate.of(2027, 4, 14);

    private static final LocalDate TERM_3_START =
            LocalDate.of(2027, 5, 3);
    private static final LocalDate TERM_3_END =
            LocalDate.of(2027, 8, 7);

    private AcademicCalendar() {
    }

    public static int getCurrentTerm() {
        LocalDate today = LocalDate.now();

        if (!today.isBefore(TERM_1_START)
                && !today.isAfter(TERM_1_END)) {
            return 1;
        }

        if (!today.isBefore(TERM_2_START)
                && !today.isAfter(TERM_2_END)) {
            return 2;
        }

        if (!today.isBefore(TERM_3_START)
                && !today.isAfter(TERM_3_END)) {
            return 3;
        }

        // During breaks, use the upcoming term.
        if (today.isAfter(TERM_1_END)
                && today.isBefore(TERM_2_START)) {
            return 2;
        }

        if (today.isAfter(TERM_2_END)
                && today.isBefore(TERM_3_START)) {
            return 3;
        }

        return 1;
    }

    public static int getCurrentAcademicYearStart() {
        LocalDate today = LocalDate.now();

        if (today.getMonthValue() >= 9) {
            return today.getYear();
        }

        return today.getYear() - 1;
    }

    public static int getYearLevel(String universityID) {

        if (universityID == null
                || !universityID.matches("\\d{8}")) {
            throw new IllegalArgumentException(
                    "Please enter a valid 8-digit university ID."
            );
        }

        // Example: 12536261 -> admission year 2025.
        int admissionYear = 2000
                + Integer.parseInt(universityID.substring(1, 3));

        int currentAcademicYear = getCurrentAcademicYearStart();

        int yearLevel = currentAcademicYear - admissionYear + 1;

        if (yearLevel < 1) {
            throw new IllegalArgumentException(
                    "The university ID does not match a valid admission year."
            );
        }

        return yearLevel;
    }
}