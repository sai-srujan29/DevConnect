package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectMemberRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.ProjectSummaryResponseDTO;
import com.devconnect.DevConnect.dto.project.ReplaceProjectRequestDTO;
import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.ConflictException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.MemberRole;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectStatus;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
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
class ProjectServiceImplTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private DeveloperRepository developerRepository;

    @Mock
    private SkillResolver skillResolver;

    @InjectMocks
    private ProjectServiceImpl projectService;

    @Test
    void createProject_defaultsStatusToOpenAndResolvesOwnerMembersSkills() {
        Developer owner = new Developer(1L, "Alice", "alice@example.com");
        Developer contributor = new Developer(2L, "Bob", "bob@example.com");

        CreateProjectRequestDTO req = new CreateProjectRequestDTO();
        req.setTitle("DevConnect");
        req.setDescription("Platform");
        req.setOwnerId(1L);
        req.setSkills(List.of("Java"));
        req.setMembers(List.of(new ProjectMemberRequestDTO(2L, MemberRole.CONTRIBUTOR)));

        when(developerRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(developerRepository.findById(2L)).thenReturn(Optional.of(contributor));
        when(skillResolver.resolveSkills(List.of("Java"))).thenReturn(List.of(new Skill("Java", "General")));
        when(projectRepository.saveAndFlush(any(Project.class))).thenAnswer(inv -> {
            Project p = inv.getArgument(0);
            p.setProjectId(10L);
            return p;
        });

        ProjectResponseDTO result = projectService.createProject(req);
        assertThat(result.getId()).isEqualTo(10L);
        assertThat(result.getStatus()).isEqualTo(ProjectStatus.OPEN);
        assertThat(result.getOwner().getId()).isEqualTo(1L);
        assertThat(result.getMembers()).hasSize(1);
        assertThat(result.getSkills()).containsExactly("Java");
    }

    @Test
    void createProject_duplicateMember_throwsConflict() {
        Developer owner = new Developer(1L, "Alice", "alice@example.com");
        CreateProjectRequestDTO req = new CreateProjectRequestDTO();
        req.setTitle("DevConnect");
        req.setDescription("Platform");
        req.setOwnerId(1L);
        req.setMembers(List.of(
                new ProjectMemberRequestDTO(2L, MemberRole.CONTRIBUTOR),
                new ProjectMemberRequestDTO(2L, MemberRole.ADMIN)
        ));

        when(developerRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(skillResolver.resolveSkills(null)).thenReturn(List.of());

        assertThatThrownBy(() -> projectService.createProject(req))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void replaceProject_updatesAllFieldsAndSyncsMembers() {
        Developer owner1 = new Developer(1L, "Alice", "alice@example.com");
        Developer owner2 = new Developer(2L, "Bob", "bob@example.com");

        Project existing = new Project();
        existing.setProjectId(10L);
        existing.setTitle("Old");
        existing.setDescription("Old desc");
        existing.setStatus(ProjectStatus.OPEN);
        existing.setOwner(owner1);
        ProjectMember oldMember = new ProjectMember();
        oldMember.setProject(existing);
        oldMember.setDeveloper(owner2);
        oldMember.setMemberRole(MemberRole.CONTRIBUTOR);
        existing.getMembers().add(oldMember);

        ReplaceProjectRequestDTO req = new ReplaceProjectRequestDTO();
        req.setTitle("New Title");
        req.setDescription("New desc");
        req.setStatus(ProjectStatus.IN_PROGRESS);
        req.setOwnerId(2L);

        when(projectRepository.findById(10L)).thenReturn(Optional.of(existing));
        when(developerRepository.findById(2L)).thenReturn(Optional.of(owner2));
        when(skillResolver.resolveSkills(null)).thenReturn(List.of());
        when(projectRepository.saveAndFlush(any(Project.class))).thenAnswer(inv -> inv.getArgument(0));

        ProjectResponseDTO result = projectService.replaceProject(10L, req);
        assertThat(result.getTitle()).isEqualTo("New Title");
        assertThat(result.getStatus()).isEqualTo(ProjectStatus.IN_PROGRESS);
        assertThat(result.getOwner().getId()).isEqualTo(2L);
        assertThat(result.getMembers()).isEmpty();
        assertThat(result.getSkills()).isEmpty();
    }

    @Test
    void patchProject_preservesOmittedAndClearsExplicitNullOptionalCollections() {
        Developer owner = new Developer(1L, "Alice", "alice@example.com");
        Project existing = new Project();
        existing.setProjectId(10L);
        existing.setTitle("DevConnect");
        existing.setDescription("Platform");
        existing.setStatus(ProjectStatus.OPEN);
        existing.setOwner(owner);
        existing.setSkills(List.of(new Skill("Java", "General")));

        PatchProjectRequestDTO req = new PatchProjectRequestDTO();
        req.setStatus(ProjectStatus.COMPLETED);
        req.setSkills(null);

        when(projectRepository.findById(10L)).thenReturn(Optional.of(existing));
        when(skillResolver.resolveSkills(null)).thenReturn(List.of());
        when(projectRepository.saveAndFlush(any(Project.class))).thenAnswer(inv -> inv.getArgument(0));

        ProjectResponseDTO result = projectService.updateProject(10L, req);
        assertThat(result.getStatus()).isEqualTo(ProjectStatus.COMPLETED);
        assertThat(result.getTitle()).isEqualTo("DevConnect");
        assertThat(result.getSkills()).isEmpty();
    }

    @Test
    void patchProject_explicitNullOnRequiredField_throwsBadRequest() {
        Project existing = new Project();
        existing.setProjectId(10L);
        PatchProjectRequestDTO req = new PatchProjectRequestDTO();
        req.setTitle(null);

        when(projectRepository.findById(10L)).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> projectService.updateProject(10L, req))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("title");
    }

    @Test
    void getProjectsByDeveloperId_missingDeveloper_throwsNotFound() {
        when(developerRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> projectService.getProjectsByDeveloperId(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getProjectsByDeveloperId_existingDeveloper_returnsProjects() {
        Developer owner = new Developer(1L, "Alice", "alice@example.com");
        Project p = new Project();
        p.setProjectId(10L);
        p.setTitle("DevConnect");
        p.setDescription("Platform");
        p.setStatus(ProjectStatus.OPEN);
        p.setOwner(owner);

        when(developerRepository.existsById(1L)).thenReturn(true);
        when(projectRepository.findProjectsByDeveloperId(1L)).thenReturn(List.of(p));

        List<ProjectSummaryResponseDTO> result = projectService.getProjectsByDeveloperId(1L);
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getId()).isEqualTo(10L);
    }
}
