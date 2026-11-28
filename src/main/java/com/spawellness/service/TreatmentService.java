package com.spawellness.service;

import com.spawellness.exception.NotFoundException;
import com.spawellness.dto.TreatmentDTO;
import com.spawellness.dto.SpecialistDTO;
import com.spawellness.exception.UserNotFound;
import com.spawellness.model.Treatment;
import com.spawellness.model.Specialist;
import com.spawellness.repository.TreatmentRepository;
import com.spawellness.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class TreatmentService {
    private final TreatmentRepository treatmentRepository;
    private final UserRepository userRepository;

    @Autowired
    public TreatmentService(TreatmentRepository treatmentRepository, UserRepository userRepository) {
        this.treatmentRepository = treatmentRepository;
        this.userRepository = userRepository;
    }

    private List<TreatmentDTO> getTreatmentDTOS(List<TreatmentDTO> treatmentDTOs,
                                                        List<Treatment> treatments) {
        for (Treatment treatment : treatments) {
            List<SpecialistDTO> specialistDTOs = getSpecialistDTOS(treatment);

            TreatmentDTO treatmentDTO = new TreatmentDTO(treatment.getId(), treatment.getName(),
                    treatment.getDescription(), treatment.getDuration(), treatment.getPrice().toString(), specialistDTOs);
            treatmentDTOs.add(treatmentDTO);
        }
        return treatmentDTOs;
    }

    private void extractSpecialistsFromTreatmentDTO(TreatmentDTO treatmentDTO, Treatment treatment) {
        for (SpecialistDTO specialistDTO : treatmentDTO.getSpecialists()) {
            Long specialistId = Long.parseLong(specialistDTO.getId());
            Specialist specialist = (Specialist) userRepository.findById(specialistId).orElseThrow(
                    () -> new UserNotFound("Не е намерен специалист с id " + specialistId));
            treatment.addSpecialist(specialist);
        }
    }

    private List<SpecialistDTO> getSpecialistDTOS(Treatment treatment) {
        List<SpecialistDTO> specialistDTOs = new ArrayList<>();
        for (Specialist specialist : treatment.getSpecialist()) {
            SpecialistDTO specialistDTO = new SpecialistDTO(specialist.getId().toString(), specialist.getName(),
                    specialist.getEmail(), specialist.getPhone(), specialist.getRole().name(),
                    specialist.getSpaStudio().getId().toString(), specialist.getProfession().getName());
            specialistDTOs.add(specialistDTO);
        }
        return specialistDTOs;
    }

    public List<TreatmentDTO> getAllTreatmentsByStudioId(Long studioId) {
        List<TreatmentDTO> treatmentDTOs = new ArrayList<>();
        List<Treatment> treatments = treatmentRepository.findAllBySpaStudio(studioId);

        return getTreatmentDTOS(treatmentDTOs, treatments);
    }

    public List<TreatmentDTO> getAllTreatmentsBySpecialistId(Long specialistId) {
        Specialist specialist = (Specialist) userRepository.findById(specialistId).orElseThrow(
                () -> new UserNotFound("Не е намрен специалист с id " + specialistId));

        List<Treatment> treatments = specialist.getServices();

        List<TreatmentDTO> treatmentDTOs = new ArrayList<>();
        return getTreatmentDTOS(treatmentDTOs, treatments);
    }

    public List<TreatmentDTO> getAllTreatmentsByStudioIdAndProfessionId(Long studioId, Long professionId) {
        List<Treatment> treatments = treatmentRepository.findAllBySpaStudio(studioId);
        List<Treatment> treatmentsToReturn = new ArrayList<>();
        for (Treatment treatment : treatments) {
            for (Specialist specialist : treatment.getSpecialist()) {
                if (specialist.getSpaStudio().getId().equals(professionId)) {
                    treatmentsToReturn.add(treatment);
                }
            }
        }
        List<TreatmentDTO> treatmentDTOs = new ArrayList<>();
        return getTreatmentDTOS(treatmentDTOs, treatmentsToReturn);
    }

    public void update(Long id, TreatmentDTO treatmentDTO) {
        Treatment treatment = treatmentRepository.findById(id).orElseThrow(
                () -> new NotFoundException("Не е намерена услуга с id " + id));

        treatment.setName(treatmentDTO.getName());
        treatment.setDescription(treatmentDTO.getDescription());
        treatment.setDuration(treatmentDTO.getDuration());
        treatment.setPrice(new BigDecimal(treatmentDTO.getPrice()));

        List<Specialist> specialists = treatment.getSpecialist();
        specialists.clear();

        for (Specialist specialist : treatment.getSpecialist()) {
            specialist.getServices().remove(treatment);
        }

        extractSpecialistsFromTreatmentDTO(treatmentDTO, treatment);

        treatmentRepository.save(treatment);
    }

    public void delete(Long id) {
        Treatment treatment = treatmentRepository.findById(id).orElseThrow(
                () -> new NotFoundException("Не е намрена услуга с id " + id));

        treatmentRepository.delete(treatment);
    }

    public void create(TreatmentDTO treatmentDTO) {
        Treatment treatment = new Treatment();
        treatment.setName(treatmentDTO.getName());
        treatment.setDescription(treatmentDTO.getDescription());
        treatment.setDuration(treatmentDTO.getDuration());
        treatment.setPrice(new BigDecimal(treatmentDTO.getPrice()));

        extractSpecialistsFromTreatmentDTO(treatmentDTO, treatment);

        treatmentRepository.save(treatment);
    }
}
