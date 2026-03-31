package com.sewasathi.project.repository;

import com.sewasathi.project.model.Sewa;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServiceRepository extends JpaRepository<Sewa, Long> {
}