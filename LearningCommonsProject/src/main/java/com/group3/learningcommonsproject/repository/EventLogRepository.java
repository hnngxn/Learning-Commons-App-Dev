package com.group3.learningcommonsproject.repository;

import com.group3.learningcommonsproject.entity.EventLog;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

/** Loads point entries, submission tokens and locked entries used for reversals. */
public interface EventLogRepository extends JpaRepository<EventLog, Long> {

    /** @param token canonical submission UUID
     * @return saved entry for this token, if any */
    Optional<EventLog> findBySubmissionToken(String token);

    /** @return point entries newest first, using ID to break date ties */
    java.util.List<EventLog> findAllByOrderByEventDateDescIdDesc();

    /** @param id original entry identifier
     * @return entry locked against concurrent reversal updates */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from EventLog e where e.id = :id")
    Optional<EventLog> findByIdForUpdate(@Param("id") Long id);
}