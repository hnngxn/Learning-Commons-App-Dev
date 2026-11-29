package com.group3.learningcommonsproject.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "Event_Log")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EventLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "staff_id")
    private StaffInfo staff;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "point_event_id", nullable = false)
    private PointEvent pointEvent;

    @Column(name = "points_applied", nullable = false)
    private int pointsApplied;

    @Column(name = "event_date", nullable = false)
    private LocalDate eventDate;

    @Column(name = "comments", length = 255)
    private String comments;
}