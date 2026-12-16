package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import com.devconnect.DevConnect.service.Mapper.DeveloperMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class DeveloperServiceImpl implements DeveloperService {
    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository, SkillRepository skillRepository) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return developerRepository.findAll().stream().map(DeveloperMapper::toResponse).toList();
    }

    @Override
    public DeveloperResponseDTO getDeveloperByID(Long developerId) {
        return developerRepository.findById(developerId).map(DeveloperMapper::toResponse).orElse(null);
    }

    @Override
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        return developerRepository.findDevelopersBySkill(skill).stream().map(DeveloperMapper::toResponse).toList();
    }

    @Override
    @Transactional
    public DeveloperResponseDTO addDeveloper(CreateDeveloperRequestDTO requestDTO) {
        checkRequiredFields(requestDTO.getName(), requestDTO.getEmail(), requestDTO.getPhoneNumber(), requestDTO.getBio());
        checkDuplicateDetails(requestDTO.getEmail(), requestDTO.getPhoneNumber(), requestDTO.getLinkedInURL(), requestDTO.getGithubInURL(), null);

        Developer developer = new Developer();
        developer.setName(requestDTO.getName());
        developer.setEmail(requestDTO.getEmail());
        developer.setPhoneNumber(requestDTO.getPhoneNumber());
        developer.setBio(requestDTO.getBio());
        developer.setCity(requestDTO.getCity());
        developer.setSkills(getSkills(requestDTO.getSkillIds()));
        developer.setLinkedInURL(normalizeOptional(requestDTO.getLinkedInURL()));
        developer.setGithubInURL(normalizeOptional(requestDTO.getGithubInURL()));
        developer.setYearsOfExperience(requestDTO.getYearsOfExperience());

        return DeveloperMapper.toResponse(developerRepository.save(developer));
    }

    @Override
    @Transactional
    public DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO requestDTO) {
        Developer developer = developerRepository.findById(developerId).orElse(null);
        if (developer == null) return null;

        checkRequiredFields(requestDTO.getName(), requestDTO.getEmail(), requestDTO.getPhoneNumber(), requestDTO.getBio());
        checkDuplicateDetails(requestDTO.getEmail(), requestDTO.getPhoneNumber(), requestDTO.getLinkedInURL(), requestDTO.getGithubInURL(), developerId);

        developer.setName(requestDTO.getName());
        developer.setEmail(requestDTO.getEmail());
        developer.setPhoneNumber(requestDTO.getPhoneNumber());
        developer.setBio(requestDTO.getBio());
        developer.setCity(requestDTO.getCity());
        developer.setSkills(getSkills(requestDTO.getSkillIds()));
        developer.setLinkedInURL(normalizeOptional(requestDTO.getLinkedInURL()));
        developer.setGithubInURL(normalizeOptional(requestDTO.getGithubInURL()));
        developer.setYearsOfExperience(requestDTO.getYearsOfExperience());

        return DeveloperMapper.toResponse(developerRepository.save(developer));
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO requestDTO) {
        Developer developer = developerRepository.findById(developerId).orElse(null);
        if (developer == null) return null;

        checkDuplicateDetails(requestDTO.getEmail(), requestDTO.getPhoneNumber(), requestDTO.getLinkedInURL(), requestDTO.getGithubInURL(), developerId);

        if (requestDTO.getName() != null) developer.setName(requestDTO.getName());
        if (requestDTO.getEmail() != null) developer.setEmail(requestDTO.getEmail());
        if (requestDTO.getPhoneNumber() != null) developer.setPhoneNumber(requestDTO.getPhoneNumber());
        if (requestDTO.getBio() != null) developer.setBio(requestDTO.getBio());
        if (requestDTO.getCity() != null) developer.setCity(requestDTO.getCity());
        if (requestDTO.getSkillIds() != null) developer.setSkills(getSkills(requestDTO.getSkillIds()));
        if (requestDTO.getLinkedInURL() != null) developer.setLinkedInURL(normalizeOptional(requestDTO.getLinkedInURL()));
        if (requestDTO.getGithubInURL() != null) developer.setGithubInURL(normalizeOptional(requestDTO.getGithubInURL()));
        if (requestDTO.getYearsOfExperience() != null) developer.setYearsOfExperience(requestDTO.getYearsOfExperience());

        return DeveloperMapper.toResponse(developerRepository.save(developer));
    }

    private List<Skill> getSkills(List<Long> skillIds) {
        if (skillIds == null || skillIds.isEmpty()) return List.of();
        if (skillIds.stream().anyMatch(id -> id == null)) {
            throw new IllegalArgumentException("skillIds cannot contain null values");
        }
        List<Long> uniqueIds = skillIds.stream().distinct().toList();
        List<Skill> skills = skillRepository.findAllById(uniqueIds);
        if (skills.size() != uniqueIds.size()) {
            throw new IllegalArgumentException("One or more skillIds do not exist");
        }
        return skills;
    }

    private void checkRequiredFields(String name, String email, String phoneNumber, String bio) {
        if (isBlank(name) || isBlank(email) || isBlank(phoneNumber) || isBlank(bio)) {
            throw new IllegalArgumentException("name, email, phoneNumber and bio are required");
        }
    }

    private void checkDuplicateDetails(String email, String phoneNumber, String linkedInURL, String githubInURL, Long currentDeveloperId) {
        checkDuplicate(developerRepository.findByEmail(email), currentDeveloperId, "email");
        checkDuplicate(developerRepository.findByPhoneNumber(phoneNumber), currentDeveloperId, "phoneNumber");
        if (!isBlank(linkedInURL)) checkDuplicate(developerRepository.findByLinkedInURL(linkedInURL), currentDeveloperId, "linkedInURL");
        if (!isBlank(githubInURL)) checkDuplicate(developerRepository.findByGithubInURL(githubInURL), currentDeveloperId, "githubInURL");
    }

    private void checkDuplicate(Optional<Developer> existing, Long currentDeveloperId, String field) {
        if (existing.isPresent() && !existing.get().getDeveloperId().equals(currentDeveloperId)) {
            throw new IllegalStateException(field + " already exists");
        }
    }

    private String normalizeOptional(String value) {
        return value == null || value.isBlank() ? null : value;
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
