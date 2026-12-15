package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.ProjectSummaryResponseDTO;
import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.ConflictException;
import com.devconnect.DevConnect.exception.GlobalExceptionHandler;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectStatus;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.service.ProjectService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProjectController.class)
@Import(GlobalExceptionHandler.class)
class ProjectControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProjectService projectService;

    @Test
    void createProject_returnsCreated() throws Exception {
        when(projectService.createProject(any())).thenReturn(sampleProjectResponse(10L));

        String body = """
                {
                  "title": "DevConnect API",
                  "description": "Collaboration backend",
                  "ownerId": 1,
                  "skills": ["Java", "PostgreSQL"],
                  "members": [
                    { "developerId": 2, "memberRole": "CONTRIBUTOR" }
                  ]
                }
                """;

        mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.owner.id").value(1))
                .andExpect(jsonPath("$.status").value("OPEN"));
    }

    @Test
    void createProject_missingOwner_returnsNotFound() throws Exception {
        when(projectService.createProject(any()))
                .thenThrow(new ResourceNotFoundException("Owner developer not found with id: 999"));

        String body = """
                {
                  "title": "DevConnect API",
                  "description": "Collaboration backend",
                  "ownerId": 999
                }
                """;

        mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isNotFound());
    }

    @Test
    void createProject_duplicateMember_returnsConflict() throws Exception {
        when(projectService.createProject(any()))
                .thenThrow(new ConflictException("Duplicate member assignment for developerId: 2"));

        String body = """
                {
                  "title": "DevConnect API",
                  "description": "Collaboration backend",
                  "ownerId": 1,
                  "members": [
                    { "developerId": 2, "memberRole": "CONTRIBUTOR" },
                    { "developerId": 2, "memberRole": "ADMIN" }
                  ]
                }
                """;

        mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict());
    }

    @Test
    void getAllProjects_returnsSummaryList() throws Exception {
        when(projectService.getAllProjects()).thenReturn(List.of(sampleProjectSummary(10L)));

        mockMvc.perform(get("/api/v1/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(10))
                .andExpect(jsonPath("$[0].ownerId").value(1))
                .andExpect(jsonPath("$[0].members").doesNotExist());
    }

    @Test
    void getProjectById_found_returnsOk() throws Exception {
        when(projectService.getProjectById(10L)).thenReturn(sampleProjectResponse(10L));

        mockMvc.perform(get("/api/v1/projects/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.title").value("DevConnect API"));
    }

    @Test
    void getProjectById_missing_returnsNotFound() throws Exception {
        when(projectService.getProjectById(99L))
                .thenThrow(new ResourceNotFoundException("Project not found with id: 99"));

        mockMvc.perform(get("/api/v1/projects/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void replaceProject_missingRequiredStatus_returnsBadRequest() throws Exception {
        String body = """
                {
                  "title": "DevConnect API",
                  "description": "Updated description",
                  "ownerId": 1
                }
                """;

        mockMvc.perform(put("/api/v1/projects/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.status").exists());
    }

    @Test
    void replaceProject_valid_returnsOk() throws Exception {
        when(projectService.replaceProject(eq(10L), any())).thenReturn(sampleProjectResponse(10L));

        String body = """
                {
                  "title": "DevConnect API v2",
                  "description": "Updated description",
                  "status": "IN_PROGRESS",
                  "ownerId": 1,
                  "skills": ["Java"]
                }
                """;

        mockMvc.perform(put("/api/v1/projects/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10));
    }

    @Test
    void patchProject_tracksProvidedVsOmittedFields() throws Exception {
        when(projectService.updateProject(eq(10L), any())).thenReturn(sampleProjectResponse(10L));

        String body = """
                {
                  "status": "COMPLETED",
                  "skills": null
                }
                """;

        mockMvc.perform(patch("/api/v1/projects/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk());

        ArgumentCaptor<PatchProjectRequestDTO> captor = ArgumentCaptor.forClass(PatchProjectRequestDTO.class);
        verify(projectService).updateProject(eq(10L), captor.capture());

        PatchProjectRequestDTO captured = captor.getValue();
        assertThat(captured.hasField("status")).isTrue();
        assertThat(captured.getStatus()).isEqualTo(ProjectStatus.COMPLETED);
        assertThat(captured.hasField("skills")).isTrue();
        assertThat(captured.getSkills()).isNull();
        assertThat(captured.hasField("title")).isFalse();
        assertThat(captured.hasField("ownerId")).isFalse();
    }

    @Test
    void patchProject_explicitNullOnRequiredField_returnsBadRequest() throws Exception {
        when(projectService.updateProject(eq(10L), any()))
                .thenThrow(new BadRequestException("Field 'title' cannot be null or blank"));

        mockMvc.perform(patch("/api/v1/projects/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\": null}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void searchProjectsBySkill_returnsMatches() throws Exception {
        when(projectService.getProjectsBySkill("Java")).thenReturn(List.of(sampleProjectSummary(10L)));

        mockMvc.perform(get("/api/v1/projects/search").param("skill", "Java"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(10));
    }

    @Test
    void getProjectsByDeveloperId_returnsMatches() throws Exception {
        when(projectService.getProjectsByDeveloperId(1L)).thenReturn(List.of(sampleProjectSummary(10L)));

        mockMvc.perform(get("/api/v1/projects/developer/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(10));
    }

    private ProjectResponseDTO sampleProjectResponse(Long id) {
        return ProjectResponseDTO.from(sampleProjectEntity(id));
    }

    private ProjectSummaryResponseDTO sampleProjectSummary(Long id) {
        return ProjectSummaryResponseDTO.from(sampleProjectEntity(id));
    }

    private Project sampleProjectEntity(Long id) {
        Developer owner = new Developer(1L, "Alice Smith", "alice@example.com", "+1-555-123-4567");
        Project project = new Project();
        project.setProjectId(id);
        project.setTitle("DevConnect API");
        project.setDescription("Collaboration backend");
        project.setStatus(ProjectStatus.OPEN);
        project.setOwner(owner);
        project.setSkills(List.of(new Skill("Java", "Backend")));
        return project;
    }
}
