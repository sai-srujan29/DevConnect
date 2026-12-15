package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperSummaryResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.ReplaceDeveloperRequestDTO;
import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.ConflictException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillResolver skillResolver;

    public DeveloperServiceImpl(DeveloperRepository developerRepository, SkillResolver skillResolver) {
        this.developerRepository = developerRepository;
        this.skillResolver = skillResolver;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperSummaryResponseDTO> getAllDevelopers() {
        return developerRepository.findAll().stream()
                .map(DeveloperSummaryResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponseDTO getDeveloperByID(Long developerId) {
        Developer developer = findDeveloperOrThrow(developerId);
        return DeveloperResponseDTO.from(developer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperSummaryResponseDTO> getDevelopersBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            throw new BadRequestException("Query parameter 'skill' must not be blank");
        }
        return developerRepository.findDevelopersBySkill(skill.trim()).stream()
                .map(DeveloperSummaryResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional
    public DeveloperResponseDTO addDeveloper(CreateDeveloperRequestDTO requestDTO) {
        String email = requestDTO.getEmail().trim();
        String phoneNumber = requestDTO.getPhoneNumber().trim();
        String githubUrl = normalizeOptional(requestDTO.getGitHubUrl());
        String linkedinUrl = normalizeOptional(requestDTO.getLinkedInUrl());

        validateUniqueFields(null, email, phoneNumber, githubUrl, linkedinUrl);

        Developer newDeveloper = new Developer();
        newDeveloper.setName(requestDTO.getName().trim());
        newDeveloper.setEmail(email);
        newDeveloper.setPhoneNumber(phoneNumber);
        newDeveloper.setBio(requestDTO.getBio().trim());
        newDeveloper.setCity(normalizeOptional(requestDTO.getCity()));
        newDeveloper.setYearsOfExperience(requestDTO.getYearsOfExperience());
        newDeveloper.setGithubInURL(githubUrl);
        newDeveloper.setLinkedInURL(linkedinUrl);
        newDeveloper.setSkills(skillResolver.resolveSkills(requestDTO.getSkills()));

        Developer savedDeveloper = developerRepository.saveAndFlush(newDeveloper);
        return DeveloperResponseDTO.from(savedDeveloper);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO replaceDeveloper(Long developerId, ReplaceDeveloperRequestDTO requestDTO) {
        Developer existing = findDeveloperOrThrow(developerId);

        String email = requestDTO.getEmail().trim();
        String phoneNumber = requestDTO.getPhoneNumber().trim();
        String githubUrl = normalizeOptional(requestDTO.getGitHubUrl());
        String linkedinUrl = normalizeOptional(requestDTO.getLinkedInUrl());

        validateUniqueFields(developerId, email, phoneNumber, githubUrl, linkedinUrl);

        existing.setName(requestDTO.getName().trim());
        existing.setEmail(email);
        existing.setPhoneNumber(phoneNumber);
        existing.setBio(requestDTO.getBio().trim());
        existing.setCity(normalizeOptional(requestDTO.getCity()));
        existing.setYearsOfExperience(requestDTO.getYearsOfExperience());
        existing.setGithubInURL(githubUrl);
        existing.setLinkedInURL(linkedinUrl);
        existing.setSkills(skillResolver.resolveSkills(requestDTO.getSkills()));

        Developer saved = developerRepository.saveAndFlush(existing);
        return DeveloperResponseDTO.from(saved);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO requestDTO) {
        Developer existing = findDeveloperOrThrow(developerId);

        if (requestDTO.hasField("name")) {
            existing.setName(requireNonBlank(requestDTO.getName(), "name"));
        }
        if (requestDTO.hasField("email")) {
            existing.setEmail(requireNonBlank(requestDTO.getEmail(), "email"));
        }
        if (requestDTO.hasField("phoneNumber")) {
            existing.setPhoneNumber(requireNonBlank(requestDTO.getPhoneNumber(), "phoneNumber"));
        }
        if (requestDTO.hasField("bio")) {
            existing.setBio(requireNonBlank(requestDTO.getBio(), "bio"));
        }
        if (requestDTO.hasField("yearsOfExperience")) {
            if (requestDTO.getYearsOfExperience() == null) {
                throw new BadRequestException("Field 'yearsOfExperience' cannot be null");
            }
            existing.setYearsOfExperience(requestDTO.getYearsOfExperience());
        }
        if (requestDTO.hasField("city")) {
            existing.setCity(normalizeOptional(requestDTO.getCity()));
        }
        if (requestDTO.hasField("gitHubUrl")) {
            existing.setGithubInURL(normalizeOptional(requestDTO.getGitHubUrl()));
        }
        if (requestDTO.hasField("linkedInUrl")) {
            existing.setLinkedInURL(normalizeOptional(requestDTO.getLinkedInUrl()));
        }

        validateUniqueFields(
                developerId,
                existing.getEmail(),
                existing.getPhoneNumber(),
                existing.getGithubInURL(),
                existing.getLinkedInURL()
        );

        if (requestDTO.hasField("skills")) {
            existing.setSkills(skillResolver.resolveSkills(requestDTO.getSkills()));
        }

        Developer saved = developerRepository.saveAndFlush(existing);
        return DeveloperResponseDTO.from(saved);
    }

    private Developer findDeveloperOrThrow(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer not found with id: " + developerId));
    }

    private void validateUniqueFields(
            Long currentDeveloperId,
            String email,
            String phoneNumber,
            String githubUrl,
            String linkedinUrl) {
        developerRepository.findByEmail(email)
                .filter(found -> !found.getDeveloperId().equals(currentDeveloperId))
                .ifPresent(found -> {
                    throw new ConflictException("A developer with email '" + email + "' already exists");
                });

        developerRepository.findByPhoneNumber(phoneNumber)
                .filter(found -> !found.getDeveloperId().equals(currentDeveloperId))
                .ifPresent(found -> {
                    throw new ConflictException("A developer with phone number '" + phoneNumber + "' already exists");
                });

        if (githubUrl != null) {
            developerRepository.findByGithubInURL(githubUrl)
                    .filter(found -> !found.getDeveloperId().equals(currentDeveloperId))
                    .ifPresent(found -> {
                        throw new ConflictException("A developer with GitHub URL '" + githubUrl + "' already exists");
                    });
        }

        if (linkedinUrl != null) {
            developerRepository.findByLinkedInURL(linkedinUrl)
                    .filter(found -> !found.getDeveloperId().equals(currentDeveloperId))
                    .ifPresent(found -> {
                        throw new ConflictException("A developer with LinkedIn URL '" + linkedinUrl + "' already exists");
                    });
        }
    }

    private String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new BadRequestException("Field '" + fieldName + "' cannot be null or blank");
        }
        return value.trim();
    }

    private String normalizeOptional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
