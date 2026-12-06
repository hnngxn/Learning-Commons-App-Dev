package com.group3.learningcommonsproject.repository;

import com.group3.learningcommonsproject.entity.SemesterPointResetEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Persists per-employee reset history and retrieves it in deterministic staff order. */
public interface SemesterPointResetEntryRepository
        extends JpaRepository<SemesterPointResetEntry, Long> {

    /** @param resetId saved semester header identifier
     * @return immutable balance history ordered by staff identifier */
    List<SemesterPointResetEntry> findByReset_IdOrderByStaff_Id(Long resetId);
}