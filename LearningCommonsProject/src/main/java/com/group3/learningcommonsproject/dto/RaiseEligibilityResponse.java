package com.group3.learningcommonsproject.dto;

/**
 * Point-threshold lookup result; it is not an email-delivery result.
 *
 * @param staffId staff identifier
 * @param fullName staff display name
 * @param currentPoints current balance
 * @param eligibilityThreshold raise point threshold
 * @param eligible whether the threshold is met
 */
public record RaiseEligibilityResponse(
        Long staffId,
        String fullName,
        int currentPoints,
        int eligibilityThreshold,
        boolean eligible
) {
}