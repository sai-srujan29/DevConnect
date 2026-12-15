package com.devconnect.DevConnect.dto.developer;

import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;

import java.util.List;

/**
 * Bounded list-item response DTO for Developer collection endpoints (list all, skill-based search).
 * Omits bulky bio, private contact details, timestamps, and nested project lists.
 */
public class DeveloperSummaryResponseDTO {

    private Long id;
    private String name;
    private String email;
    private String city;
    private Double yearsOfExperience;
    private String githubUrl;
    private List<String> skills;
    private int ownedProjectCount;
    private int enrolledProjectCount;

    public DeveloperSummaryResponseDTO() {
    }

    public static DeveloperSummaryResponseDTO from(Developer developer) {
        DeveloperSummaryResponseDTO summary = new DeveloperSummaryResponseDTO();
        summary.id = developer.getDeveloperId();
        summary.name = developer.getName();
        summary.email = developer.getEmail();
        summary.city = developer.getCity();
        summary.yearsOfExperience = developer.getYearsOfExperience();
        summary.githubUrl = developer.getGithubInURL();
        summary.skills = developer.getSkills() == null
                ? List.of()
                : developer.getSkills().stream()
                        .map(Skill::getName)
                        .sorted()
                        .toList();
        summary.ownedProjectCount = developer.getOwnedProjects() == null
                ? 0
                : developer.getOwnedProjects().size();
        summary.enrolledProjectCount = developer.getEnrolledProjects() == null
                ? 0
                : developer.getEnrolledProjects().size();
        return summary;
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

    public String getCity() {
        return city;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public List<String> getSkills() {
        return skills;
    }

    public int getOwnedProjectCount() {
        return ownedProjectCount;
    }

    public int getEnrolledProjectCount() {
        return enrolledProjectCount;
    }
}
