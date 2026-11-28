package com.spawellness.service;

import com.spawellness.exception.ConflictException;
import com.spawellness.dto.ProfessionDTO;
import com.spawellness.model.Profession;
import com.spawellness.enums.Role;
import com.spawellness.model.Specialist;
import com.spawellness.model.User;
import com.spawellness.repository.ProfessionRepository;
import com.spawellness.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ProfessionService {
    private final ProfessionRepository professionRepository;
    private final UserRepository userRepository;

    @Autowired
    public ProfessionService(ProfessionRepository professionRepository, UserRepository userRepository) {
        this.professionRepository = professionRepository;
        this.userRepository = userRepository;
    }

    public List<ProfessionDTO> getAll() {
        List<ProfessionDTO> professions = new ArrayList<>();
        for(Profession profession : professionRepository.findAll()) {
            professions.add(new ProfessionDTO(profession.getName(), profession.getId()));
        }
        return professions;
    }

    public List<ProfessionDTO> getAllBySpaStudioId(Long spaStudioId) {
        List<Profession> professions = professionRepository.findAllBySpaStudioId(spaStudioId);

        List<ProfessionDTO> professionDTOs = new ArrayList<>();
        for(Profession profession : professions) {
            professionDTOs.add(new ProfessionDTO(profession.getName(), profession.getId()));
        }

        return professionDTOs;
    }

    public List<ProfessionDTO> getAllByTreatmentId(Long treatmentId) {
        List<Profession> professions = professionRepository.findAllByTreatmentId(treatmentId);

        List<ProfessionDTO> professionDTOs = new ArrayList<>();
        for(Profession profession : professions) {
            professionDTOs.add(new ProfessionDTO(profession.getName(), profession.getId()));
        }

        return professionDTOs;
    }

    public void deleteById(Long id) {
        List<User> users = userRepository.findByRole(Role.SPECIALIST);
        for(User user : users){
            Specialist specialist = (Specialist) user;
            if(specialist.getProfession().getId().equals(id)){
                throw new ConflictException("Тази професия е свързана със специалист с email " +
                        specialist.getEmail() + " и не може да бъде изтрита");
            }
        }
        professionRepository.deleteById(id);
    }

    public void create(ProfessionDTO professionDTO) {
        String professionName = professionDTO.name();
        Optional<Profession> profession = professionRepository.findByName(professionName);
        if(profession.isPresent()) {
            throw new ConflictException("Вече съществува професия с име " + professionName);
        } else {
            professionRepository.save(new Profession(professionName));
        }
    }
}
