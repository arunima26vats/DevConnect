
package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public DeveloperServiceImpl(
            DeveloperRepository developerRepository,
            SkillRepository skillRepository) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return developerRepository.findAll().stream()
                .map(DeveloperResponseDTO::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponseDTO getDeveloperById(Long developerId) {
        Developer developer = developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Developer", "id", developerId));
        return DeveloperResponseDTO.from(developer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        return developerRepository.getDeveloperBySkill(skill).stream()
                .map(DeveloperResponseDTO::from).toList();
    }

    @Override
    @Transactional
    public DeveloperResponseDTO createDeveloper(CreateDeveloperRequestDTO dto) {
        if (developerRepository.existsByEmailOrPhoneNumber(
                dto.getEmail(), dto.getPhoneNumber())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Email or phone number already exists");
        }

        Developer developer = new Developer();
        developer.setName(dto.getName());
        developer.setEmail(dto.getEmail());
        developer.setPhoneNumber(dto.getPhoneNumber());
        developer.setBio(dto.getBio());
        developer.setGitHubURL(dto.getGithubUrl());
        developer.setLinkedInURL(dto.getLinkedInUrl());
        developer.setYearsOfExperience(dto.getYearsOfExperience());

        if (dto.getSkills() != null) {
            List<Skill> skills = dto.getSkills().stream()
                    .distinct()
                    .map(name -> skillRepository.findByNameIgnoreCase(name)
                            .orElseThrow(() -> new ResponseStatusException(
                                    HttpStatus.BAD_REQUEST,
                                    "Skill not found: " + name)))
                    .toList();

            developer.addSkills(skills);
        }

        return DeveloperResponseDTO.from(developerRepository.save(developer));
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(
            Long developerId, UpdateDeveloperRequestDTO dto) {

        Developer developer = developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Developer", "id", developerId));

        if (developerRepository.existsByEmailAndDeveloperIdNot(
                dto.getEmail(), developerId)
                || developerRepository.existsByPhoneNumberAndDeveloperIdNot(
                dto.getPhoneNumber(), developerId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Email or phone number already exists");
        }

        developer.setName(dto.getName());
        developer.setEmail(dto.getEmail());
        developer.setPhoneNumber(dto.getPhoneNumber());
        developer.setBio(dto.getBio());
        developer.setGitHubURL(dto.getGithubUrl());
        developer.setLinkedInURL(dto.getLinkedInUrl());
        developer.setYearsOfExperience(dto.getYearsOfExperience());

        return DeveloperResponseDTO.from(developerRepository.save(developer));
    }

    @Override
    @Transactional
    public DeveloperResponseDTO patchDeveloper(
            Long developerId, PatchDeveloperRequestDTO dto) {

        Developer developer = developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Developer", "id", developerId));

        if (dto.getEmail() != null
                && developerRepository.existsByEmailAndDeveloperIdNot(
                dto.getEmail(), developerId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Email already exists");
        }

        if (dto.getPhoneNumber() != null
                && developerRepository.existsByPhoneNumberAndDeveloperIdNot(
                dto.getPhoneNumber(), developerId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Phone number already exists");
        }

        if (dto.getName() != null) developer.setName(dto.getName());
        if (dto.getEmail() != null) developer.setEmail(dto.getEmail());
        if (dto.getPhoneNumber() != null) developer.setPhoneNumber(dto.getPhoneNumber());
        if (dto.getBio() != null) developer.setBio(dto.getBio());
        if (dto.getGithubUrl() != null) developer.setGitHubURL(dto.getGithubUrl());
        if (dto.getLinkedInUrl() != null) developer.setLinkedInURL(dto.getLinkedInUrl());
        if (dto.getYearsOfExperience() != null) {
            developer.setYearsOfExperience(dto.getYearsOfExperience());
        }

        return DeveloperResponseDTO.from(developerRepository.save(developer));
    }
}
