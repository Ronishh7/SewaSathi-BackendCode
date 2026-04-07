package com.sewasathi.project.repository;

import com.sewasathi.project.model.Assignment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {
    List<Assignment> findByTechnicianId(Long technicianId);
}