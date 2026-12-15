package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.ReplaceDeveloperRequestDTO;
import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.ConflictException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DeveloperServiceImplTest {

    @Mock
    private DeveloperRepository developerRepository;

    @Mock
    private SkillResolver skillResolver;

    @InjectMocks
    private DeveloperServiceImpl developerService;

    @Test
    void addDeveloper_persistsAllFieldsAndSkills() {
        CreateDeveloperRequestDTO req = new CreateDeveloperRequestDTO(
                "Alice", "alice@example.com", "+15551234567", "Backend dev", 4.0, "alice-dev", "https://linkedin.com/in/alice");
        req.setCity("NYC");
        req.setSkills(List.of("Java"));

        when(developerRepository.findByEmail("alice@example.com")).thenReturn(Optional.empty());
        when(developerRepository.findByPhoneNumber("+15551234567")).thenReturn(Optional.empty());
        when(developerRepository.findByGithubInURL("alice-dev")).thenReturn(Optional.empty());
        when(developerRepository.findByLinkedInURL("https://linkedin.com/in/alice")).thenReturn(Optional.empty());
        when(skillResolver.resolveSkills(List.of("Java"))).thenReturn(List.of(new Skill("Java", "General")));
        when(developerRepository.saveAndFlush(any(Developer.class))).thenAnswer(inv -> {
            Developer d = inv.getArgument(0);
            d.setDeveloperId(1L);
            return d;
        });

        DeveloperResponseDTO result = developerService.addDeveloper(req);
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getGithubUrl()).isEqualTo("alice-dev");
        assertThat(result.getLinkedinUrl()).isEqualTo("https://linkedin.com/in/alice");
        assertThat(result.getCity()).isEqualTo("NYC");
        assertThat(result.getSkills()).containsExactly("Java");
    }

    @Test
    void addDeveloper_duplicateEmail_throwsConflict() {
        CreateDeveloperRequestDTO req = new CreateDeveloperRequestDTO(
                "Alice", "alice@example.com", "+15551234567", "Backend dev", 4.0, null, null);
        when(developerRepository.findByEmail("alice@example.com"))
                .thenReturn(Optional.of(new Developer(99L, "Other", "alice@example.com")));

        assertThatThrownBy(() -> developerService.addDeveloper(req))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void replaceDeveloper_clearsOmittedOptionalFields() {
        Developer existing = existingDeveloper(1L);
        ReplaceDeveloperRequestDTO req = new ReplaceDeveloperRequestDTO();
        req.setName("Alice Replaced");
        req.setEmail("alice@example.com");
        req.setPhoneNumber("+15551234567");
        req.setBio("New bio");
        req.setYearsOfExperience(6.0);

        when(developerRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(developerRepository.findByEmail("alice@example.com")).thenReturn(Optional.of(existing));
        when(developerRepository.findByPhoneNumber("+15551234567")).thenReturn(Optional.of(existing));
        when(skillResolver.resolveSkills(null)).thenReturn(List.of());
        when(developerRepository.saveAndFlush(any(Developer.class))).thenAnswer(inv -> inv.getArgument(0));

        DeveloperResponseDTO result = developerService.replaceDeveloper(1L, req);
        assertThat(result.getName()).isEqualTo("Alice Replaced");
        assertThat(result.getCity()).isNull();
        assertThat(result.getGithubUrl()).isNull();
        assertThat(result.getLinkedinUrl()).isNull();
        assertThat(result.getSkills()).isEmpty();
    }

    @Test
    void patchDeveloper_preservesOmittedFieldsAndClearsExplicitNullOptionalFields() {
        Developer existing = existingDeveloper(1L);
        PatchDeveloperRequestDTO req = new PatchDeveloperRequestDTO();
        req.setBio("Updated bio");
        req.setCity(null);

        when(developerRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(developerRepository.findByEmail("alice@example.com")).thenReturn(Optional.of(existing));
        when(developerRepository.findByPhoneNumber("+15551234567")).thenReturn(Optional.of(existing));
        when(developerRepository.findByGithubInURL("alice-dev")).thenReturn(Optional.of(existing));
        when(developerRepository.findByLinkedInURL("https://linkedin.com/in/alice")).thenReturn(Optional.of(existing));
        when(developerRepository.saveAndFlush(any(Developer.class))).thenAnswer(inv -> inv.getArgument(0));

        DeveloperResponseDTO result = developerService.updateDeveloper(1L, req);
        assertThat(result.getBio()).isEqualTo("Updated bio");
        assertThat(result.getCity()).isNull();
        assertThat(result.getName()).isEqualTo("Alice");
        assertThat(result.getGithubUrl()).isEqualTo("alice-dev");
        assertThat(result.getSkills()).containsExactly("Java");
    }

    @Test
    void patchDeveloper_explicitNullOnRequiredField_throwsBadRequest() {
        Developer existing = existingDeveloper(1L);
        PatchDeveloperRequestDTO req = new PatchDeveloperRequestDTO();
        req.setName(null);

        when(developerRepository.findById(1L)).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> developerService.updateDeveloper(1L, req))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("name");
    }

    @Test
    void getDeveloperById_missing_throwsNotFound() {
        when(developerRepository.findById(404L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> developerService.getDeveloperByID(404L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    private Developer existingDeveloper(Long id) {
        Developer d = new Developer(id, "Alice", "alice@example.com", "+15551234567");
        d.setBio("Original bio");
        d.setCity("Seattle");
        d.setYearsOfExperience(5.0);
        d.setGithubInURL("alice-dev");
        d.setLinkedInURL("https://linkedin.com/in/alice");
        d.setSkills(List.of(new Skill("Java", "General")));
        return d;
    }
}
