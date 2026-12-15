package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.MemberRole;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Request item DTO representing a developer membership assignment on a Project by developer ID and role.
 */
public class ProjectMemberRequestDTO {

    @NotNull(message = "Member developerId is required")
    @Positive(message = "Member developerId must be positive")
    private Long developerId;

    @NotNull(message = "Member role is required")
    private MemberRole memberRole;

    public ProjectMemberRequestDTO() {
    }

    public ProjectMemberRequestDTO(Long developerId, MemberRole memberRole) {
        this.developerId = developerId;
        this.memberRole = memberRole;
    }

    public Long getDeveloperId() {
        return developerId;
    }

    public void setDeveloperId(Long developerId) {
        this.developerId = developerId;
    }

    public MemberRole getMemberRole() {
        return memberRole;
    }

    public void setMemberRole(MemberRole memberRole) {
        this.memberRole = memberRole;
    }
}
