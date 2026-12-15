package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.Developer;

/**
 * Bounded summary DTO representing a project's owner without exposing nested entity graphs.
 */
public class ProjectOwnerSummaryDTO {

    private Long id;
    private String name;
    private String email;

    public ProjectOwnerSummaryDTO() {
    }

    public static ProjectOwnerSummaryDTO from(Developer owner) {
        ProjectOwnerSummaryDTO dto = new ProjectOwnerSummaryDTO();
        dto.id = owner.getDeveloperId();
        dto.name = owner.getName();
        dto.email = owner.getEmail();
        return dto;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }
}
