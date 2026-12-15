package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectStatus;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Request DTO for partial update of a Project (PATCH /api/v1/projects/{id}).
 *
 * Partial-update contract:
 * - Omitted fields (where {@link #hasField(String)} is false) remain unchanged.
 * - Explicit null on required/non-nullable fields (title, description, status, ownerId)
 *   is rejected with HTTP 400 Bad Request.
 * - Explicit null or empty list on optional collections (skills, members) clears that collection;
 *   a non-empty list replaces it.
 * - Server-controlled fields (projectId, createdAt, updatedAt) are excluded.
 */
public class PatchProjectRequestDTO {

    @JsonIgnore
    private final Set<String> providedFields = new HashSet<>();

    @Size(min = 3, max = 150, message = "Title must be between 3 and 150 characters")
    private String title;

    @Size(min = 1, max = 2000, message = "Description must be between 1 and 2000 characters")
    private String description;

    private ProjectStatus status;

    @Positive(message = "Owner ID must be positive")
    private Long ownerId;

    private List<@NotBlank(message = "Skill name must not be blank") String> skills;

    private List<@Valid ProjectMemberRequestDTO> members;

    public PatchProjectRequestDTO() {
    }

    @JsonIgnore
    public boolean hasField(String fieldName) {
        return providedFields.contains(fieldName);
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
        this.providedFields.add("title");
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
        this.providedFields.add("description");
    }

    public ProjectStatus getStatus() {
        return status;
    }

    public void setStatus(ProjectStatus status) {
        this.status = status;
        this.providedFields.add("status");
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
        this.providedFields.add("ownerId");
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
        this.providedFields.add("skills");
    }

    public List<ProjectMemberRequestDTO> getMembers() {
        return members;
    }

    public void setMembers(List<ProjectMemberRequestDTO> members) {
        this.members = members;
        this.providedFields.add("members");
    }
}
