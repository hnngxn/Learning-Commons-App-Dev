package com.group3.learningcommonsproject.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Represents a point-related event in the system.
 * Each event has a name, type, minimum and maximum point values,
 * and an active status indicating whether the event is available.
 */

@Entity
@Table(name = "Point_Events")
@Getter
@Setter
@NoArgsConstructor
public class PointEvent {

    /** Unique identifier for the point event. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Name of the point event. */
    private String eventName;

    /** Category or type of the point event. */
    private String eventType;

    /** Minimum number of points associated with the event. */
    private int minPoints;

    /** Maximum number of points associated with the event. */
    private int maxPoints;

    /** Indicates whether the event is currently active. Defaults to true. */
    private boolean active = true;
}