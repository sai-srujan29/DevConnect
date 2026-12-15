package com.devconnect.DevConnect.dto.developer;

import com.devconnect.DevConnect.model.MemberRole;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectStatus;

import java.time.LocalDateTime;

/**
 * Bounded summary DTO representing a developer's membership in a project inside {@link DeveloperResponseDTO}.
 */
public class DeveloperEnrolledProjectSummaryDTO {

    private Long projectId;
    private String title;
    private ProjectStatus status;
    private MemberRole memberRole;
    private LocalDateTime joinedAt;

    public DeveloperEnrolledProjectSummaryDTO() {
    }

    public static DeveloperEnrolledProjectSummaryDTO from(ProjectMember projectMember) {
        DeveloperEnrolledProjectSummaryDTO dto = new DeveloperEnrolledProjectSummaryDTO();
        dto.projectId = projectMember.getProject().getProjectId();
        dto.title = projectMember.getProject().getTitle();
        dto.status = projectMember.getProject().getStatus();
        dto.memberRole = projectMember.getMemberRole();
        dto.joinedAt = projectMember.getJoinedAt();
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

    public MemberRole getMemberRole() {
        return memberRole;
    }

    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }
}
