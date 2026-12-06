package com.group3.learningcommonsproject.dto;

import java.util.List;

/**
 * Semester and explicit continuing roster; staff omitted from the list keep their balances.
 *
 * @param year semester year from 2000 through 2100
 * @param term Spring, Summer or Fall
 * @param employees unique continuing staff selections
 */
public record SemesterPointResetRequest(
        Integer year,
        SemesterTerm term,
        List<EmployeeSelection> employees
) {

    /** Supported academic term names persisted by the reset schema. */
    public enum SemesterTerm {
        /** Spring academic term. */ SPRING,
        /** Summer academic term. */ SUMMER,
        /** Fall academic term. */ FALL
    }

    /** Continuing roster categories: NEW starts at 65 and RETURNING at 70. */
    public enum EmployeeStatus {
        /** New hire starting at 65 points. */ NEW,
        /** Returning employee starting at 70 points. */ RETURNING
    }

    /**
     * One continuing employee and their starting-balance category.
     *
     * @param staffId staff identifier
     * @param status NEW for 65 points or RETURNING for 70
     */
    public record EmployeeSelection(
            Long staffId,
            EmployeeStatus status
    ) {
    }
}