package com.group3.learningcommonsproject.repository;

import com.group3.learningcommonsproject.entity.PointEvent;
import org.springframework.data.jpa.repository.JpaRepository;
/** Loads point definitions, including active-only options for new entries. */
public interface PointEventRepository extends JpaRepository<PointEvent, Long>{
    /** @param sort deterministic option ordering
     * @return active event definitions eligible for new entries */
    java.util.List<PointEvent> findByActiveTrue(org.springframework.data.domain.Sort sort);
}
