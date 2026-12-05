package com.group3.learningcommonsproject.repository;

import com.group3.learningcommonsproject.entity.StaffInfo;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;


/** Shared staff persistence for program filters, eligibility queries and locked point updates. */
public interface StaffInfoRepository extends JpaRepository<StaffInfo, Long> {
    /** @param programId program identifier
     * @return staff assigned to the program */
    List<StaffInfo> findByPrograms_Id(Long programId);
    /** @param fullName staff account name
     * @return matching account records; callers must handle ambiguous names */
    List<StaffInfo> findByFullNameIgnoreCase(String fullName);
    /** @param minimumPoints inclusive eligibility threshold
     * @return qualifying staff ordered by balance descending then ID */
    List<StaffInfo> findByCurrentPointsGreaterThanEqualOrderByCurrentPointsDescIdAsc(Integer minimumPoints);

    /** @param id staff identifier
     * @return staff row locked before changing its point balance */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from StaffInfo s where s.id = :id")
    Optional<StaffInfo> findByIdForUpdate(@Param("id") Long id);
}
