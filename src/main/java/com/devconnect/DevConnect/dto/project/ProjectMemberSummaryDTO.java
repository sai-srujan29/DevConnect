package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.MemberRole;
import com.devconnect.DevConnect.model.ProjectMember;

import java.time.LocalDateTime;

/**
 * Bounded summary DTO representing a project member inside {@link ProjectResponseDTO}.
 */
public class ProjectMemberSummaryDTO {

    private Long developerId;
    private String developerName;
    private MemberRole memberRole;
    private LocalDateTime joinedAt;

    public ProjectMemberSummaryDTO() {
    }

    public static ProjectMemberSummaryDTO from(ProjectMember member) {
        ProjectMemberSummaryDTO dto = new ProjectMemberSummaryDTO();
        dto.developerId = member.getDeveloper().getDeveloperId();
        dto.developerName = member.getDeveloper().getName();
        dto.memberRole = member.getMemberRole();
        dto.joinedAt = member.getJoinedAt();
        return dto;
    }

    public Long getDeveloperId() {
        return developerId;
    }

    public String getDeveloperName() {
        return developerName;
    }

    public MemberRole getMemberRole() {
        return memberRole;
    }

    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }
}
