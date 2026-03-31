package com.sewasathi.project.repository;

import com.sewasathi.project.model.Technician;
import com.sewasathi.project.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
  public interface TechnicianRepository extends JpaRepository<Technician, Long> {
    Optional<Technician> findByUser(User user);
    Optional<Technician> findByUserEmail(String email);
}