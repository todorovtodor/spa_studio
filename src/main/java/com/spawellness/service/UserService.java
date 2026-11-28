package com.spawellness.service;

import com.spawellness.exception.ConflictException;
import com.spawellness.dto.CreateSpecialistDTO;
import com.spawellness.dto.ReceptionistDTO;
import com.spawellness.dto.SpecialistDTO;
import com.spawellness.dto.UserDTO;
import com.spawellness.enums.Role;
import com.spawellness.exception.SpaStudioNotFoundException;
import com.spawellness.exception.EmailAlreadyExistsException;
import com.spawellness.exception.ProfessionNotFoundException;
import com.spawellness.exception.UserNotFound;
import com.spawellness.model.*;
import com.spawellness.repository.SpaStudioRepository;
import com.spawellness.repository.ProfessionRepository;
import com.spawellness.repository.UserRepository;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final SpaStudioRepository spaStudioRepository;
    private final ProfessionRepository professionRepository;
    private final EntityManager entityManager;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, SpaStudioRepository spaStudioRepository,
                       ProfessionRepository professionRepository, EntityManager entityManager,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.spaStudioRepository = spaStudioRepository;
        this.professionRepository = professionRepository;
        this.entityManager = entityManager;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Не е намерен потребител с email: " + email));

        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getEmail())
                .password(user.getPassword())
                .roles(user.getRole().name())
                .build();
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Не е намерен потребител с email: " + email));
    }

    public List<Receptionist> findAllReceptionists() {
        List<Receptionist> receptionists = new ArrayList<>();
        List<User> users = userRepository.findByRole(Role.RECEPTIONIST);
        for (User user : users) {
            receptionists.add((Receptionist) user);
        }
        return receptionists;
    }

    public List<Specialist> findAllSpecialists() {
        List<Specialist> receptionists = new ArrayList<>();
        List<User> users = userRepository.findByRole(Role.SPECIALIST);
        for (User user : users) {
            receptionists.add((Specialist) user);
        }
        return receptionists;
    }

    public UserDTO getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFound("Не е намерен потребител с id: " + id));

        String userId = user.getId().toString();
        String name = user.getName();
        String email = user.getEmail();
        String phone = user.getPhone();
        String role = user.getRole().name();

        if (user instanceof Specialist specialist) {
            return new SpecialistDTO(
                    userId, name, email, phone, role,
                    specialist.getSpaStudio().getDisplayName(),
                    specialist.getProfession().getName()
            );
        } else if (user instanceof Receptionist receptionist) {
            return new ReceptionistDTO(
                    userId, name, email, phone, role,
                    receptionist.getSpaStudio().getDisplayName(),
                    receptionist.getSpaStudio().getId().toString()
            );
        }
        return new UserDTO(userId, name, email, phone, role);
    }

    public List<UserDTO> getAllUsers() {
        List<UserDTO> userDTOList = new ArrayList<>();
        for (User user : userRepository.findAll()) {
            userDTOList.add(new UserDTO(user.getId().toString(), user.getName(),
                    user.getEmail(), user.getPhone(), user.getRole().name()));
        }
        return userDTOList;
    }


    public List<SpecialistDTO> findAllSpecialistBySpaStudio(Long spaStudioId) {
        List<SpecialistDTO> specialistsDTO = new ArrayList<>();
        for (Specialist specialist : findAllSpecialists()) {
            if (specialist.getSpaStudio().getId().equals(spaStudioId)) {
                specialistsDTO.add(new SpecialistDTO(specialist.getId().toString(), specialist.getName(),
                        specialist.getEmail(), specialist.getPhone(), specialist.getRole().name(),
                        specialist.getSpaStudio().getDisplayName(), specialist.getProfession().getName()));
            }
        }
        return specialistsDTO;
    }

    public List<SpecialistDTO> findAllSpecialistByTreatment(Long treatmentId) {
        List<SpecialistDTO> specialistsDTO = new ArrayList<>();
        for (Specialist specialist : findAllSpecialists()) {
            for (Treatment treatment : specialist.getServices()) {
                if (treatment.getId().equals(treatmentId)) {
                    specialistsDTO.add(new SpecialistDTO(specialist.getId().toString(), specialist.getName(),
                            specialist.getEmail(), specialist.getPhone(), specialist.getRole().name(),
                            specialist.getSpaStudio().getDisplayName(), specialist.getProfession().getName()));
                }
            }
        }
        return specialistsDTO;
    }

    public List<SpecialistDTO> findAllSpecialistByProfession(Long professionId) {
        List<SpecialistDTO> specialistsDTO = new ArrayList<>();
        for (Specialist specialist : findAllSpecialists()) {
            if (specialist.getProfession().getId().equals(professionId)) {
                specialistsDTO.add(new SpecialistDTO(specialist.getId().toString(), specialist.getName(),
                        specialist.getEmail(), specialist.getPhone(), specialist.getRole().name(),
                        specialist.getSpaStudio().getDisplayName(), specialist.getProfession().getName()));
            }

        }
        return specialistsDTO;
    }

    public boolean isManager(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFound("Не е намерен потребител с id: " + userId));
        return !spaStudioRepository.findByManager(user).isEmpty();
    }

    public void deleteById(Long id) {
        if (!isManager(id)) {
            userRepository.deleteById(id);
        } else {
            throw new ConflictException("Този потребител е мениджър на салон и не може да бъде изтрит!");
        }
    }

    /** Non-admins may edit only their own profile: no role change, no moving between studios. */
    public void update(Long id, UserDTO userDTO, boolean actorIsAdmin) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFound("Не е намерен потребител с id: " + id));

        if (!actorIsAdmin) {
            if (!user.getRole().name().equals(userDTO.getRole())) {
                throw new AccessDeniedException("Само администратор може да сменя роля");
            }
            userDTO.setSpaStudio(null);
        }

        List<SpaStudio> spaStudiosToBeUpdated = spaStudioRepository.findByManager(user);
        updateSpaStudios(spaStudiosToBeUpdated, null);

        User newUser = updateTransactional(user, userDTO);
        updateSpaStudios(spaStudiosToBeUpdated, newUser);
    }

    public User updateSpecialist(Long id, SpecialistDTO specialistDTO) {
        Specialist toBeUpdated = (Specialist) userRepository.findById(id)
                .orElseThrow(() -> new UserNotFound("Не е намерен потребител с id: " + id));

        String newName = specialistDTO.getName();
        String newEmail = specialistDTO.getEmail();
        String newPhone = specialistDTO.getPhone();

        String newProfessionName = specialistDTO.getProfession();
        Profession profession = professionRepository.findByName(newProfessionName)
                .orElseThrow(() -> new ProfessionNotFoundException("Не е открита професия: " + newProfessionName));

        toBeUpdated.setName(newName);
        toBeUpdated.setEmail(newEmail);
        toBeUpdated.setPhone(newPhone);
        toBeUpdated.setProfession(profession);
        return userRepository.save(toBeUpdated);
    }

    private void updateSpaStudios(List<SpaStudio> spaStudios, User newUser) {
        for (SpaStudio spaStudio : spaStudios) {
            spaStudio.setManager(newUser);
            spaStudioRepository.save(spaStudio);
        }
    }

    public void createSpecialist(CreateSpecialistDTO specialistDTO) {
        userRepository.findByEmail(specialistDTO.email()).ifPresent(user -> {
            throw new EmailAlreadyExistsException("Вече има потребител, регистриран с този имейл!");
        });

        String encodedPassword = passwordEncoder.encode(specialistDTO.password());

        Long spaStudioId = specialistDTO.spaStudioId();
        SpaStudio spaStudio = spaStudioRepository.findById(spaStudioId)
                .orElseThrow(() -> new SpaStudioNotFoundException("Не е намерен салон с id" + spaStudioId));

        Long professionId = Long.valueOf(specialistDTO.profession());
        Profession profession = professionRepository.findById(professionId)
                .orElseThrow(() -> new ProfessionNotFoundException("Не е открита професия: " + professionId));

        Specialist specialist = new Specialist(specialistDTO.name(), specialistDTO.email(), encodedPassword,
                specialistDTO.phone(), spaStudio, profession);
        userRepository.save(specialist);
    }

    @Transactional
    protected User updateTransactional(User toBeUpdated, UserDTO userDTO) {
        String newName = userDTO.getName();
        String newEmail = userDTO.getEmail();
        String newPhone = userDTO.getPhone();
        String newRole = userDTO.getRole();
        String password = toBeUpdated.getPassword();
        String newProfession = userDTO.getProfession();

        if (userDTO.getPassword() != null && !userDTO.getPassword().isBlank()) {
            password = passwordEncoder.encode(userDTO.getPassword());
        }

        // Проверка дали ролята се е променила
        if (!toBeUpdated.getRole().name().equals(newRole)) {
            this.deleteUser(toBeUpdated);

            User newUser;
            switch (newRole) {
                case "ADMIN" -> {
                    newUser = new Admin(newName, newEmail, password, newPhone);
                }
                case "CUSTOMER" -> {
                    newUser = new Customer(newName, newEmail, password, newPhone);
                }
                case "RECEPTIONIST" -> {
                    Long newSpaStudioId = Long.parseLong(userDTO.getSpaStudio());
                    SpaStudio spaStudio = spaStudioRepository.findById(newSpaStudioId).orElseThrow(
                            () -> new SpaStudioNotFoundException("Не е намерен салон с id: " + newSpaStudioId));

                    newUser = new Receptionist(newName, newEmail, password, newPhone, spaStudio);
                }
                case "SPECIALIST" -> {
                    Long newSpaStudioId = Long.parseLong(userDTO.getSpaStudio());
                    SpaStudio spaStudio = spaStudioRepository.findById(newSpaStudioId).orElseThrow(
                            () -> new SpaStudioNotFoundException("Не е намерен салон с id: " + newSpaStudioId));
                    Profession profession = professionRepository.findByName(newProfession)
                            .orElseThrow(() -> new ProfessionNotFoundException("Не е открита професия: " + newProfession));
                    newUser = new Specialist(newName, newEmail, password, newPhone, spaStudio, profession);
                }
                default -> throw new IllegalArgumentException("Невалидна роля: " + newRole);
            }

            return save(newUser);
        } else {
            // Ако ролята е същата, само обновяваме полетата
            toBeUpdated.setName(newName);
            toBeUpdated.setEmail(newEmail);
            toBeUpdated.setPhone(newPhone);
            toBeUpdated.setPassword(password);

            switch (newRole) {
                case "RECEPTIONIST" -> {
                    if(userDTO.getSpaStudio() != null) {
                        Long newSpaStudioId = Long.parseLong(userDTO.getSpaStudio());
                        Receptionist receptionist = (Receptionist) toBeUpdated;
                        SpaStudio spaStudio = spaStudioRepository.findById(newSpaStudioId).orElseThrow(
                                () -> new SpaStudioNotFoundException("Не е намерен салон с id: " + newSpaStudioId));
                        receptionist.setSpaStudio(spaStudio);
                    }
                }
                case "SPECIALIST" -> {
                    Specialist specialist = (Specialist) toBeUpdated;

                    Profession profession = professionRepository.findByName(newProfession)
                            .orElseThrow(() -> new ProfessionNotFoundException("Не е открита професия: " + newProfession));
                    specialist.setProfession(profession);

                    if(userDTO.getSpaStudio() != null) {
                        Long newSpaStudioId = Long.parseLong(userDTO.getSpaStudio());
                        SpaStudio spaStudio = spaStudioRepository.findById(newSpaStudioId).orElseThrow(
                                () -> new SpaStudioNotFoundException("Не е намерен салон с id: " + newSpaStudioId));
                        specialist.setSpaStudio(spaStudio);

                    }
                }
            }

            return userRepository.save(toBeUpdated);
        }
    }

    @Transactional(Transactional.TxType.REQUIRES_NEW)
    protected void deleteUser(User user) {
        userRepository.deleteById(user.getId());
        userRepository.flush();
        entityManager.detach(user);
        entityManager.clear();
    }

    @Transactional(Transactional.TxType.REQUIRES_NEW)
    protected User save(User user) {
        return userRepository.saveAndFlush(user);
    }
}
