package com.group3.learningcommonsproject.dto;

import java.time.Instant;

/**
 * Saved reversal audit information and the balance after applying its offset.
 *
 * @param reversalId saved audit identifier
 * @param eventLogId original entry identifier
 * @param staffId affected staff identifier
 * @param pointsAdjustment signed offset applied
 * @param currentPoints resulting staff balance
 * @param reason saved trimmed explanation
 * @param reversedAt audit creation time
 */
public record PointReversalResponse(
        Long reversalId,
        Long eventLogId,
        Long staffId,
        int pointsAdjustment,
        int currentPoints,
        String reason,
        Instant reversedAt
) {
}