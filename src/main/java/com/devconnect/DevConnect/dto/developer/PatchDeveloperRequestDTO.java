package com.devconnect.DevConnect.dto.developer;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.*;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Request DTO for partial update of a Developer (PATCH /api/v1/developers/{id}).
 *
 * Partial-update contract:
 * - Omitted fields (where {@link #hasField(String)} is false) remain unchanged.
 * - Explicit null on required/non-nullable fields (name, email, phoneNumber, bio, yearsOfExperience)
 *   is rejected with HTTP 400 Bad Request.
 * - Explicit null on optional scalar fields (city, gitHubUrl, linkedInUrl) clears the field to null.
 * - Explicit null or empty list on skills clears the developer's skills; a non-empty list replaces them.
 * - Server-controlled fields (developerId, createdAt, updatedAt) are excluded.
 */
public class PatchDeveloperRequestDTO {

    @JsonIgnore
    private final Set<String> providedFields = new HashSet<>();

    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;

    @Email(message = "Email must be a valid email address")
    @Size(max = 255, message = "Email must not exceed 255 characters")
    private String email;

    @Pattern(
            regexp = "^\\+?[0-9\\s\\-()]{7,20}$",
            message = "Phone number must be 7-20 characters and may contain digits, spaces, hyphens, parentheses, and an optional leading +"
    )
    private String phoneNumber;

    @Size(min = 1, max = 2000, message = "Bio must be between 1 and 2000 characters")
    private String bio;

    @Size(max = 100, message = "City must not exceed 100 characters")
    private String city;

    @Min(value = 0, message = "Years of experience cannot be negative")
    @Max(value = 60, message = "Years of experience cannot exceed 60")
    private Double yearsOfExperience;

    @Size(max = 255, message = "GitHub URL must not exceed 255 characters")
    @Pattern(
            regexp = "^(https?://(www\\.)?github\\.com/)?[a-zA-Z0-9]([a-zA-Z0-9-]{0,37}[a-zA-Z0-9])?/?$",
            message = "GitHub handle/URL must contain a valid GitHub username (1-39 alphanumeric/hyphen characters, not starting or ending with a hyphen)"
    )
    private String gitHubUrl;

    @Size(max = 255, message = "LinkedIn URL must not exceed 255 characters")
    private String linkedInUrl;

    private List<@NotBlank(message = "Skill name must not be blank") String> skills;

    public PatchDeveloperRequestDTO() {
    }

    @JsonIgnore
    public boolean hasField(String fieldName) {
        return providedFields.contains(fieldName);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
        this.providedFields.add("name");
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
        this.providedFields.add("email");
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
        this.providedFields.add("phoneNumber");
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
        this.providedFields.add("bio");
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
        this.providedFields.add("city");
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Double yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
        this.providedFields.add("yearsOfExperience");
    }

    public String getGitHubUrl() {
        return gitHubUrl;
    }

    public void setGitHubUrl(String gitHubUrl) {
        this.gitHubUrl = gitHubUrl;
        this.providedFields.add("gitHubUrl");
    }

    public String getLinkedInUrl() {
        return linkedInUrl;
    }

    public void setLinkedInUrl(String linkedInUrl) {
        this.linkedInUrl = linkedInUrl;
        this.providedFields.add("linkedInUrl");
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
        this.providedFields.add("skills");
    }
}
