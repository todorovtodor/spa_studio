package com.spawellness.repository;

import com.spawellness.model.Treatment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TreatmentRepository extends JpaRepository<Treatment, Long> {

    @Query("SELECT DISTINCT s FROM Treatment s JOIN s.specialists sp WHERE sp.spaStudio.id = :studioId")
    List<Treatment> findAllBySpaStudio(@Param("studioId") Long studioId);

    Optional<Treatment> findById(Long id);
}
