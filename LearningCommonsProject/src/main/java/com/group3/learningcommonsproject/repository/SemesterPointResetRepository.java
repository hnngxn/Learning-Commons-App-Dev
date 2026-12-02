package com.group3.learningcommonsproject.repository;

import com.group3.learningcommonsproject.entity.SemesterPointReset;
import org.springframework.data.jpa.repository.JpaRepository;

/** Persists semester headers and detects semesters that have already been reset. */
public interface SemesterPointResetRepository
        extends JpaRepository<SemesterPointReset, Long> {

    /** @return most recently saved reset for the current-semester display */
    java.util.Optional<SemesterPointReset> findTopByOrderByResetAtDescIdDesc();

    /** @param semesterYear academic year
     * @param semesterTerm stored term name
     * @return whether this semester already has a reset */
    boolean existsBySemesterYearAndSemesterTerm(
            int semesterYear,
            String semesterTerm
    );
}
