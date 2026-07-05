package com.spawellness.repository;

import com.spawellness.model.Profession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;


public interface ProfessionRepository extends JpaRepository<Profession, Long> {
    List<Profession> findAll();

    Optional<Profession> findByName(String name);

    Optional<Profession> findById(Long id);

    @Query("SELECT DISTINCT p FROM Profession p " +
            "JOIN p.specialists s " +
            "JOIN s.spaStudio b " +
            "WHERE b.id = :spaStudioId")
    List<Profession> findAllBySpaStudioId(@Param("spaStudioId") Long spaStudioId);


        @Query("SELECT DISTINCT p FROM Profession p " +
                        "JOIN p.specialists s " +
                        "JOIN s.treatments t " +
                        "WHERE t.id = :treatmentId")
        List<Profession> findAllByTreatmentId(@Param("treatmentId") Long treatmentId);

}
