package com.group3.learningcommonsproject.dto;

/**
 * Required explanation for reversing an original point entry.
 *
 * @param reason nonblank reversal explanation, at most 255 trimmed characters
 */
public record PointReversalRequest(String reason) {
}