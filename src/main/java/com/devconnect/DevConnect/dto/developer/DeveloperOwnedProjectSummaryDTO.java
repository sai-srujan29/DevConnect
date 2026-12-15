package com.devconnect.DevConnect.dto.developer;

import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectStatus;

/**
 * Bounded summary DTO representing a project owned by a developer inside {@link DeveloperResponseDTO}.
 */
public class DeveloperOwnedProjectSummaryDTO {

    private Long projectId;
    private String title;
    private ProjectStatus status;

    public DeveloperOwnedProjectSummaryDTO() {
    }

    public static DeveloperOwnedProjectSummaryDTO from(Project project) {
        DeveloperOwnedProjectSummaryDTO dto = new DeveloperOwnedProjectSummaryDTO();
        dto.projectId = project.getProjectId();
        dto.title = project.getTitle();
        dto.status = project.getStatus();
        return dto;
    }

    public Long getProjectId() {
        return projectId;
    }

    public String getTitle() {
        return title;
    }

    public ProjectStatus getStatus() {
        return status;
    }
}
