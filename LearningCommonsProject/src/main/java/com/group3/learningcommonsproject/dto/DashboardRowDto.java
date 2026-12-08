package com.group3.learningcommonsproject.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Carries the staff details and calculated eligibility presentation fields for one dashboard row.
 */
@Getter
@AllArgsConstructor
public class DashboardRowDto {
    /** Staff record identifier. */
    private Long id;
    /** Staff member's full name. */
    private String fullName;
    /** First assigned position. */
    private String position1;
    /** Supervisor for the first position. */
    private String supervisor1;
    /** Optional second assigned position. */
    private String position2;
    /** Optional supervisor for the second position. */
    private String supervisor2;
    /** Current point balance used to determine eligibility status. */
    private int currentPoints;

    /**
     * Determines the staff member's eligibility status from their point balance.
     *
     * @return {@code Termination} for 0 or fewer points, {@code Probation} through 40,
     *         {@code Good standing} below 125, or {@code Raise eligible} otherwise
     */
    public String getStatus() {
        if (currentPoints <= 0) return "Termination";
        if (currentPoints <= 40) return "Probation";
        if (currentPoints < 125) return "Good standing";
        return "Raise eligible";
    }

    /**
     * Returns the CSS class key corresponding to the eligibility status.
     *
     * @return one of {@code termination}, {@code probation}, {@code good}, or {@code raise}
     */
    public String getStatusKey() {
        if (currentPoints <= 0) return "termination";
        if (currentPoints <= 40) return "probation";
        if (currentPoints < 125) return "good";
        return "raise";
    }

    /**
     * Joins the assigned positions, omitting the optional second position when absent.
     *
     * @return the first position, optionally followed by the second
     */
    public String getPositions() {
        return hasSecondPosition() ? position1 + ", " + position2 : position1;
    }

    /**
     * Joins the supervisors, omitting the optional second supervisor when the second position
     * is absent.
     *
     * @return the first supervisor, optionally followed by the second
     */
    public String getSupervisors() {
        return hasSecondPosition() ? supervisor1 + ", " + supervisor2 : supervisor1;
    }

    /** @return whether a non-blank second position is assigned */
    private boolean hasSecondPosition() {
        return position2 != null && !position2.isBlank();
    }
}