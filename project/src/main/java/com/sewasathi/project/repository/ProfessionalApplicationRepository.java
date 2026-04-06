package com.sewasathi.project.repository;

import com.sewasathi.project.model.ProfessionalApplication;
import com.sewasathi.project.model.ApplicationStatus;
import com.sewasathi.project.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProfessionalApplicationRepository extends JpaRepository<ProfessionalApplication, Long> {

    List<ProfessionalApplication> findByStatus(ApplicationStatus status);

    Optional<ProfessionalApplication> findByUser(User user);

    List<ProfessionalApplication> findByStatusOrderBySubmittedDateDesc(ApplicationStatus status);

    List<ProfessionalApplication> findAllByOrderBySubmittedDateDesc();

    boolean existsByUserAndStatus(User user, ApplicationStatus status);
}
