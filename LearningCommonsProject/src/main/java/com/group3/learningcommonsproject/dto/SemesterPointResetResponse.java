package com.group3.learningcommonsproject.dto;

import java.time.Instant;
import java.util.List;

/**
 * Committed semester reset with saved per-employee before/after values.
 *
 * @param resetId saved header identifier
 * @param year semester year
 * @param term semester name
 * @param resetAt audit creation time
 * @param employeesUpdated number of continuing staff reset
 * @param employees saved before/after balances
 */
public record SemesterPointResetResponse(
        Long resetId,
        int year,
        String term,
        Instant resetAt,
        int employeesUpdated,
        List<EmployeeResult> employees
) {
    /**
     * One employee's balance transition recorded by the reset.
     * @param staffId staff identifier
     * @param status saved roster category
     * @param previousPoints balance before reset
     * @param startingPoints assigned starting balance
     */
    public record EmployeeResult(
            Long staffId,
            String status,
            int previousPoints,
            int startingPoints
    ) {
    }
}