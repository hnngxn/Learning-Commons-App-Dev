package com.group3.learningcommonsproject.repository;

import com.group3.learningcommonsproject.entity.StaffInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface StaffInfoRepository extends JpaRepository<StaffInfo, Long> {
    List<StaffInfo> findByPrograms_Id(Long programId);
}
