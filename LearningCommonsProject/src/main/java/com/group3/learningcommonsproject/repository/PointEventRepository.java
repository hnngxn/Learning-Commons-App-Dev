package com.group3.learningcommonsproject.repository;

import com.group3.learningcommonsproject.entity.PointEvent;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Persistence operations for {@link PointEvent} entities.
 */
public interface PointEventRepository extends JpaRepository<PointEvent, Long> {
}
