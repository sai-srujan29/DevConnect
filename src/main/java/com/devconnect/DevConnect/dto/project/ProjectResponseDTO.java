package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectStatus;
import com.devconnect.DevConnect.model.Skill;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Single-object response DTO for Project endpoints (GET by ID, POST, PUT, PATCH).
 * Represents owner and members via bounded summary DTOs rather than nested entity graphs.
 */
public class ProjectResponseDTO {

    private Long id;
    private String title;
    private String description;
    private ProjectStatus status;
    private ProjectOwnerSummaryDTO owner;
    private List<ProjectMemberSummaryDTO> members;
    private List<String> skills;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public ProjectResponseDTO() {
    }

    public static ProjectResponseDTO from(Project project) {
        ProjectResponseDTO dto = new ProjectResponseDTO();
        dto.id = project.getProjectId();
        dto.title = project.getTitle();
        dto.description = project.getDescription();
        dto.status = project.getStatus();
        dto.owner = project.getOwner() == null ? null : ProjectOwnerSummaryDTO.from(project.getOwner());
        dto.members = project.getMembers() == null
                ? List.of()
                : project.getMembers().stream()
                        .map(ProjectMemberSummaryDTO::from)
                        .toList();
        dto.skills = project.getSkills() == null
                ? List.of()
                : project.getSkills().stream()
                        .map(Skill::getName)
                        .sorted()
                        .toList();
        dto.createdAt = project.getCreatedAt();
        dto.updatedAt = project.getUpdatedAt();
        return dto;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    public ProjectOwnerSummaryDTO getOwner() {
        return owner;
    }

    public List<ProjectMemberSummaryDTO> getMembers() {
        return members;
    }

    public List<String> getSkills() {
        return skills;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
