package com.group3.learningcommonsproject.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import com.group3.learningcommonsproject.entity.StaffInfo;
import com.group3.learningcommonsproject.entity.PointEvent;

/** Original signed point entry with immutable-at-entry receipt snapshots and a unique submission token. */
@Entity
@Table(name = "Event_Log")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class EventLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "staff_id", nullable = false)
    private StaffInfo staff;

    @ManyToOne
    @JoinColumn(name = "point_event_id", nullable = false)
    private PointEvent pointEvent;

    @Column(name = "points_applied")
    private int pointsApplied;

    @Column(name = "event_date")
    private LocalDate eventDate;
    private String comments;

    @Column(name = "submission_token", length = 36, unique = true)
    private String submissionToken;

    @Column(name = "balance_after")
    private Integer balanceAfter;

    @Column(name = "position_at_entry", length = 255)
    private String positionAtEntry;

    @Column(name = "supervisor_at_entry", length = 255)
    private String supervisorAtEntry;

    @Column(name = "entered_by", length = 255)
    private String enteredBy;
}