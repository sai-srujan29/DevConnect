package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectStatus;
import com.devconnect.DevConnect.model.Skill;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Bounded list-item response DTO for Project collection endpoints
 * (list all, skill-based search, and projects by developer ID).
 */
public class ProjectSummaryResponseDTO {

    private Long id;
    private String title;
    private String description;
    private ProjectStatus status;
    private Long ownerId;
    private String ownerName;
    private List<String> skills;
    private int memberCount;
    private LocalDateTime createdAt;

    public ProjectSummaryResponseDTO() {
    }

    public static ProjectSummaryResponseDTO from(Project project) {
        ProjectSummaryResponseDTO dto = new ProjectSummaryResponseDTO();
        dto.id = project.getProjectId();
        dto.title = project.getTitle();
        dto.description = project.getDescription();
        dto.status = project.getStatus();
        if (project.getOwner() != null) {
            dto.ownerId = project.getOwner().getDeveloperId();
            dto.ownerName = project.getOwner().getName();
        }
        dto.skills = project.getSkills() == null
                ? List.of()
                : project.getSkills().stream()
                        .map(Skill::getName)
                        .sorted()
                        .toList();
        dto.memberCount = project.getMembers() == null ? 0 : project.getMembers().size();
        dto.createdAt = project.getCreatedAt();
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

    public Long getOwnerId() {
        return ownerId;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public List<String> getSkills() {
        return skills;
    }

    public int getMemberCount() {
        return memberCount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
