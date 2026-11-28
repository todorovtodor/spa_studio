package com.spawellness.service;

import com.spawellness.exception.ConflictException;
import com.spawellness.dto.SpaStudioDTO;
import com.spawellness.dto.CreateUpdateSpaStudioDTO;
import com.spawellness.exception.SpaStudioAlreadyExistsException;
import com.spawellness.exception.SpaStudioNotFoundException;
import com.spawellness.model.*;
import com.spawellness.repository.SpaStudioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class SpaStudioService {

    private final SpaStudioRepository spaStudioRepository;
    private final UserService userService;

    @Autowired
    public SpaStudioService(SpaStudioRepository spaStudioRepository, UserService userService) {
        this.spaStudioRepository = spaStudioRepository;
        this.userService = userService;
    }

    private Optional<Receptionist> findReceptionistBySpaStudio(SpaStudio spaStudio) {
        return userService.findAllReceptionists().stream()
                .filter(receptionist -> spaStudio.equals(receptionist.getSpaStudio()))
                .findFirst();
    }

    private Optional<Specialist> findSpecialistBySpaStudio(SpaStudio spaStudio) {
        return userService.findAllSpecialists().stream()
                .filter(specialist -> spaStudio.equals(specialist.getSpaStudio()))
                .findFirst();
    }

    public SpaStudioDTO getSpaStudioById(Long id) {
        SpaStudio spaStudio = spaStudioRepository.findById(id)
                .orElseThrow(() -> new SpaStudioNotFoundException("Не е намерен спа център с id: " + id));
        return new SpaStudioDTO(id.toString(), spaStudio.getName(),
                spaStudio.getAddress(), spaStudio.getManager().getEmail());
    }

    public List<SpaStudioDTO> getAllStudios() {
        List<SpaStudioDTO> spaStudioDTOList = new ArrayList<>();
        for (SpaStudio studio : spaStudioRepository.findAll()) {
            spaStudioDTOList.add(new SpaStudioDTO(studio.getId().toString(), studio.getName(),
                    studio.getAddress(), studio.getManager().getName()));
        }
        return spaStudioDTOList;
    }

    public void deleteById(Long id) {
        SpaStudio spaStudio = spaStudioRepository.findById(id).orElseThrow(
                () -> new SpaStudioNotFoundException("Не е намерен спа център с id: " + id));
        if (findReceptionistBySpaStudio(spaStudio).isPresent()) {
            Receptionist receptionist = findReceptionistBySpaStudio(spaStudio).get();
            throw new ConflictException("Към този спа център има свързан рецепционист с имейл - " + receptionist.getEmail()
                    + " и не може да бъде изтрит!");
        }
        if (findSpecialistBySpaStudio(spaStudio).isPresent()) {
            Specialist specialist = findSpecialistBySpaStudio(spaStudio).get();
            throw new ConflictException("Към този спа център има свързан терапевт с мейл - " + specialist.getEmail() +
                    " и не може да бъде изтрит!");
        }
        spaStudioRepository.deleteById(id);
    }

    public void create(CreateUpdateSpaStudioDTO spaStudioDTO) {
        final String name = spaStudioDTO.getName();
        final String address = spaStudioDTO.getAddress();
        final String managerEmail = spaStudioDTO.getManagerEmail();

        User manager = userService.findByEmail(managerEmail);

        Optional<SpaStudio> spaStudioOptional = spaStudioRepository.findByNameAndAddress(name, address);
        if (spaStudioOptional.isPresent()) {
            throw new SpaStudioAlreadyExistsException("Вече има регистриран спа център на същия адрес, със същото име");
        } else {
            SpaStudio spaStudio = new SpaStudio();
            spaStudio.setName(name);
            spaStudio.setAddress(address);
            spaStudio.setManager(manager);
            spaStudioRepository.save(spaStudio);
        }
    }

    public void update(Long id, CreateUpdateSpaStudioDTO updatedStudioDto) {
        SpaStudio studio = spaStudioRepository.findById(id)
                .orElseThrow(() -> new SpaStudioNotFoundException("Не е намерен спа център с id: " + id));

        User manager = userService.findByEmail(updatedStudioDto.getManagerEmail());

        studio.setName(updatedStudioDto.getName());
        studio.setAddress(updatedStudioDto.getAddress());
        studio.setManager(manager);

        spaStudioRepository.save(studio);
    }

}
