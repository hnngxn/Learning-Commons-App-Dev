package com.group3.learningcommonsproject.dto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Wrapper types (Integer, Boolean) instead of int/boolean so a missing JSON field arrives as
// null and PointEventService can answer with a clear 400 message. With primitives, Jackson 3
// (Spring Boot 4) rejects the whole request before our code runs.

/**
 * Transfers point-event data between the API, administration pages, and service layer.
 *
 * <p>Nullable wrapper fields allow the service to distinguish omitted request values from
 * primitive defaults.</p>
 */
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class PointEventDto {
    /** Event identifier; absent when creating a new event. */
    private Long id;
    /** Display name of the event. */
    private String eventName;
    /** Event category, such as {@code Bonus} or {@code Infraction}. */
    private String eventType;
    /** Lowest point value awarded or deducted by the event. */
    private Integer minPoints;
    /** Highest point value awarded or deducted by the event. */
    private Integer maxPoints;
    /** Whether the event is active; a null update value leaves the stored value unchanged. */
    private Boolean active; // null on update = leave unchanged
}
