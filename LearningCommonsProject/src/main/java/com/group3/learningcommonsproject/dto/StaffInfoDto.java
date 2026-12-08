package com.group3.learningcommonsproject.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;

/**
 * Transfers staff details, including personal information, assigned positions,
 * supervisors, and current point balance, between the API and service layers.
 */
@Getter
@Data
@AllArgsConstructor
public class StaffInfoDto {
    /** Staff record identifier. */
    private Long id;
    /** Staff member's full name. */
    private String fullName;
    /** Staff member's email address. */
    private String email;
    /** First assigned position. */
    private String position1;
    /** Supervisor for the first position. */
    private String supervisor1;
    /** Optional second assigned position. */
    private String position2;
    /** Optional supervisor for the second position. */
    private String supervisor2;
    /** Current point balance. */
    private Integer currentPoints;
}
