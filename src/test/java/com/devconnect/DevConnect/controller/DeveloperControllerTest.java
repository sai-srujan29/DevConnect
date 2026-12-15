package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperSummaryResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectSummaryResponseDTO;
import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.ConflictException;
import com.devconnect.DevConnect.exception.GlobalExceptionHandler;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectStatus;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.service.DeveloperService;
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

@WebMvcTest(DeveloperController.class)
@Import(GlobalExceptionHandler.class)
class DeveloperControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DeveloperService developerService;

    @MockitoBean
    private ProjectService projectService;

    @Test
    void createDeveloper_returnsCreated() throws Exception {
        DeveloperResponseDTO response = sampleDeveloperResponse(1L);
        when(developerService.addDeveloper(any())).thenReturn(response);

        String body = """
                {
                  "name": "Alice Smith",
                  "email": "alice@example.com",
                  "phoneNumber": "+1-555-123-4567",
                  "bio": "Backend engineer",
                  "city": "Seattle",
                  "yearsOfExperience": 5.0,
                  "gitHubUrl": "alice-dev",
                  "linkedInUrl": "https://linkedin.com/in/alice",
                  "skills": ["Java", "Spring Boot"]
                }
                """;

        mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Alice Smith"))
                .andExpect(jsonPath("$.skills[0]").value("Java"));
    }

    @Test
    void createDeveloper_invalidPayload_returnsBadRequest() throws Exception {
        String body = """
                {
                  "name": "A",
                  "email": "not-an-email",
                  "phoneNumber": "bad",
                  "bio": "",
                  "yearsOfExperience": -1
                }
                """;

        mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.email").exists())
                .andExpect(jsonPath("$.fieldErrors.phoneNumber").exists());
    }

    @Test
    void createDeveloper_duplicate_returnsConflict() throws Exception {
        when(developerService.addDeveloper(any()))
                .thenThrow(new ConflictException("Duplicate email"));

        String body = """
                {
                  "name": "Alice Smith",
                  "email": "alice@example.com",
                  "phoneNumber": "+1-555-123-4567",
                  "bio": "Backend engineer",
                  "yearsOfExperience": 5.0
                }
                """;

        mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Duplicate email"));
    }

    @Test
    void getAllDevelopers_returnsSummaryList() throws Exception {
        when(developerService.getAllDevelopers()).thenReturn(List.of(sampleDeveloperSummary(1L)));

        mockMvc.perform(get("/api/v1/developers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Alice Smith"))
                .andExpect(jsonPath("$[0].bio").doesNotExist());
    }

    @Test
    void getAllDevelopers_empty_returnsNoContent() throws Exception {
        when(developerService.getAllDevelopers()).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/developers"))
                .andExpect(status().isNoContent());
    }

    @Test
    void getDeveloperById_found_returnsOk() throws Exception {
        when(developerService.getDeveloperByID(1L)).thenReturn(sampleDeveloperResponse(1L));

        mockMvc.perform(get("/api/v1/developers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.bio").value("Backend engineer"));
    }

    @Test
    void getDeveloperById_missing_returnsNotFound() throws Exception {
        when(developerService.getDeveloperByID(99L))
                .thenThrow(new ResourceNotFoundException("Developer not found with id: 99"));

        mockMvc.perform(get("/api/v1/developers/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void replaceDeveloper_valid_returnsOk() throws Exception {
        when(developerService.replaceDeveloper(eq(1L), any())).thenReturn(sampleDeveloperResponse(1L));

        String body = """
                {
                  "name": "Alice Updated",
                  "email": "alice@example.com",
                  "phoneNumber": "+1-555-123-4567",
                  "bio": "Principal engineer",
                  "yearsOfExperience": 8.0
                }
                """;

        mockMvc.perform(put("/api/v1/developers/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void patchDeveloper_tracksProvidedVsOmittedFields() throws Exception {
        when(developerService.updateDeveloper(eq(1L), any())).thenReturn(sampleDeveloperResponse(1L));

        String body = """
                {
                  "bio": "Updated bio",
                  "city": null
                }
                """;

        mockMvc.perform(patch("/api/v1/developers/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk());

        ArgumentCaptor<PatchDeveloperRequestDTO> captor = ArgumentCaptor.forClass(PatchDeveloperRequestDTO.class);
        verify(developerService).updateDeveloper(eq(1L), captor.capture());

        PatchDeveloperRequestDTO captured = captor.getValue();
        assertThat(captured.hasField("bio")).isTrue();
        assertThat(captured.getBio()).isEqualTo("Updated bio");
        assertThat(captured.hasField("city")).isTrue();
        assertThat(captured.getCity()).isNull();
        assertThat(captured.hasField("name")).isFalse();
        assertThat(captured.hasField("email")).isFalse();
    }

    @Test
    void patchDeveloper_explicitNullOnRequiredField_returnsBadRequest() throws Exception {
        when(developerService.updateDeveloper(eq(1L), any()))
                .thenThrow(new BadRequestException("Field 'name' cannot be null or blank"));

        mockMvc.perform(patch("/api/v1/developers/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": null}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void searchDevelopersBySkill_returnsMatches() throws Exception {
        when(developerService.getDevelopersBySkill("Java")).thenReturn(List.of(sampleDeveloperSummary(1L)));

        mockMvc.perform(get("/api/v1/developers/search").param("skill", "Java"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void getProjectsByDeveloperId_returnsProjects() throws Exception {
        when(projectService.getProjectsByDeveloperId(1L)).thenReturn(List.of(sampleProjectSummary(10L, 1L)));

        mockMvc.perform(get("/api/v1/developers/1/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(10))
                .andExpect(jsonPath("$[0].ownerId").value(1));
    }

    @Test
    void getProjectsByDeveloperId_missingDeveloper_returnsNotFound() throws Exception {
        when(projectService.getProjectsByDeveloperId(404L))
                .thenThrow(new ResourceNotFoundException("Developer not found with id: 404"));

        mockMvc.perform(get("/api/v1/developers/404/projects"))
                .andExpect(status().isNotFound());
    }

    private DeveloperResponseDTO sampleDeveloperResponse(Long id) {
        Developer dev = sampleDeveloperEntity(id);
        return DeveloperResponseDTO.from(dev);
    }

    private DeveloperSummaryResponseDTO sampleDeveloperSummary(Long id) {
        return DeveloperSummaryResponseDTO.from(sampleDeveloperEntity(id));
    }

    private Developer sampleDeveloperEntity(Long id) {
        Developer dev = new Developer(id, "Alice Smith", "alice@example.com", "+1-555-123-4567");
        dev.setBio("Backend engineer");
        dev.setCity("Seattle");
        dev.setYearsOfExperience(5.0);
        dev.setGithubInURL("alice-dev");
        dev.setSkills(List.of(new Skill("Java", "Backend"), new Skill("Spring Boot", "Backend")));
        return dev;
    }

    private ProjectSummaryResponseDTO sampleProjectSummary(Long projectId, Long ownerId) {
        Developer owner = sampleDeveloperEntity(ownerId);
        Project project = new Project();
        project.setProjectId(projectId);
        project.setTitle("DevConnect API");
        project.setDescription("Collaboration platform");
        project.setStatus(ProjectStatus.OPEN);
        project.setOwner(owner);
        return ProjectSummaryResponseDTO.from(project);
    }
}
