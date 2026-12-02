package com.group3.learningcommonsproject.repository;

import com.group3.learningcommonsproject.entity.PointReversal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/** Persists reversal audit records and looks up whether an original entry has been reversed. */
public interface PointReversalRepository
        extends JpaRepository<PointReversal, Long> {

    /** @param eventLogId original entry identifier
     * @return whether a saved reversal already exists */
    boolean existsByEventLog_Id(Long eventLogId);

    /** @param eventLogId original entry identifier
     * @return saved reversal audit record, if any */
    Optional<PointReversal> findByEventLog_Id(Long eventLogId);
}