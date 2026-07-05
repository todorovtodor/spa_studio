package com.spawellness.repository;

import com.spawellness.model.SpaStudio;
import com.spawellness.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SpaStudioRepository extends JpaRepository<SpaStudio, Long> {
    Optional<SpaStudio> findById(Long id);

    List<SpaStudio> findAll();

    Optional<SpaStudio> findByNameAndAddress(String name, String address);

    List<SpaStudio> findByManager(User manager);
}
