package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectMemberRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.ProjectSummaryResponseDTO;
import com.devconnect.DevConnect.dto.project.ReplaceProjectRequestDTO;
import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.ConflictException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.MemberRole;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectStatus;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillResolver skillResolver;

    public ProjectServiceImpl(
            ProjectRepository projectRepository,
            DeveloperRepository developerRepository,
            SkillResolver skillResolver) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillResolver = skillResolver;
    }

    @Override
    @Transactional
    public ProjectResponseDTO createProject(CreateProjectRequestDTO requestDTO) {
        Developer owner = findDeveloperOrThrow(requestDTO.getOwnerId(), "Owner developer");

        Project project = new Project();
        project.setTitle(requestDTO.getTitle().trim());
        project.setDescription(requestDTO.getDescription().trim());
        project.setStatus(requestDTO.getStatus() != null ? requestDTO.getStatus() : ProjectStatus.OPEN);
        project.setOwner(owner);
        project.setSkills(skillResolver.resolveSkills(requestDTO.getSkills()));
        syncMembers(project, requestDTO.getMembers());

        Project saved = projectRepository.saveAndFlush(project);
        return ProjectResponseDTO.from(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectSummaryResponseDTO> getAllProjects() {
        return projectRepository.findAll().stream()
                .map(ProjectSummaryResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponseDTO getProjectById(Long projectId) {
        Project project = findProjectOrThrow(projectId);
        return ProjectResponseDTO.from(project);
    }

    @Override
    @Transactional
    public ProjectResponseDTO replaceProject(Long projectId, ReplaceProjectRequestDTO requestDTO) {
        Project existing = findProjectOrThrow(projectId);
        Developer owner = findDeveloperOrThrow(requestDTO.getOwnerId(), "Owner developer");

        existing.setTitle(requestDTO.getTitle().trim());
        existing.setDescription(requestDTO.getDescription().trim());
        existing.setStatus(requestDTO.getStatus());
        existing.setOwner(owner);
        existing.setSkills(skillResolver.resolveSkills(requestDTO.getSkills()));
        syncMembers(existing, requestDTO.getMembers());

        Project saved = projectRepository.saveAndFlush(existing);
        return ProjectResponseDTO.from(saved);
    }

    @Override
    @Transactional
    public ProjectResponseDTO updateProject(Long projectId, PatchProjectRequestDTO requestDTO) {
        Project existing = findProjectOrThrow(projectId);

        if (requestDTO.hasField("title")) {
            existing.setTitle(requireNonBlank(requestDTO.getTitle(), "title"));
        }
        if (requestDTO.hasField("description")) {
            existing.setDescription(requireNonBlank(requestDTO.getDescription(), "description"));
        }
        if (requestDTO.hasField("status")) {
            if (requestDTO.getStatus() == null) {
                throw new BadRequestException("Field 'status' cannot be null");
            }
            existing.setStatus(requestDTO.getStatus());
        }
        if (requestDTO.hasField("ownerId")) {
            if (requestDTO.getOwnerId() == null) {
                throw new BadRequestException("Field 'ownerId' cannot be null");
            }
            Developer owner = findDeveloperOrThrow(requestDTO.getOwnerId(), "Owner developer");
            existing.setOwner(owner);
        }
        if (requestDTO.hasField("skills")) {
            existing.setSkills(skillResolver.resolveSkills(requestDTO.getSkills()));
        }
        if (requestDTO.hasField("members")) {
            syncMembers(existing, requestDTO.getMembers());
        }

        Project saved = projectRepository.saveAndFlush(existing);
        return ProjectResponseDTO.from(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectSummaryResponseDTO> getProjectsBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            throw new BadRequestException("Query parameter 'skill' must not be blank");
        }
        return projectRepository.findProjectsBySkill(skill.trim()).stream()
                .map(ProjectSummaryResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectSummaryResponseDTO> getProjectsByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResourceNotFoundException("Developer not found with id: " + developerId);
        }
        return projectRepository.findProjectsByDeveloperId(developerId).stream()
                .map(ProjectSummaryResponseDTO::from)
                .toList();
    }

    private Project findProjectOrThrow(Long projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));
    }

    private Developer findDeveloperOrThrow(Long developerId, String label) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException(label + " not found with id: " + developerId));
    }

    private void syncMembers(Project project, List<ProjectMemberRequestDTO> memberRequests) {
        if (memberRequests == null || memberRequests.isEmpty()) {
            project.getMembers().clear();
            return;
        }

        Map<Long, MemberRole> desiredRolesByDevId = new LinkedHashMap<>();
        for (ProjectMemberRequestDTO req : memberRequests) {
            Long devId = req.getDeveloperId();
            if (desiredRolesByDevId.containsKey(devId)) {
                throw new ConflictException("Duplicate member assignment for developerId: " + devId);
            }
            desiredRolesByDevId.put(devId, req.getMemberRole());
        }

        // Remove members no longer present
        project.getMembers().removeIf(existingMember ->
                !desiredRolesByDevId.containsKey(existingMember.getDeveloper().getDeveloperId()));

        // Update roles for retained members and index existing developer IDs
        Map<Long, ProjectMember> retainedByDevId = new LinkedHashMap<>();
        for (ProjectMember existingMember : project.getMembers()) {
            Long devId = existingMember.getDeveloper().getDeveloperId();
            existingMember.setMemberRole(desiredRolesByDevId.get(devId));
            retainedByDevId.put(devId, existingMember);
        }

        // Add new members
        for (Map.Entry<Long, MemberRole> entry : desiredRolesByDevId.entrySet()) {
            Long devId = entry.getKey();
            if (!retainedByDevId.containsKey(devId)) {
                Developer memberDev = findDeveloperOrThrow(devId, "Member developer");
                ProjectMember newMember = new ProjectMember();
                newMember.setProject(project);
                newMember.setDeveloper(memberDev);
                newMember.setMemberRole(entry.getValue());
                project.getMembers().add(newMember);
            }
        }
    }

    private String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new BadRequestException("Field '" + fieldName + "' cannot be null or blank");
        }
        return value.trim();
    }
}
