package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    List<Project> findByOwnerDeveloperId(Long developerId);

    List<Project> findByStatus(com.devconnect.DevConnect.model.ProjectStatus status);

    /**
     * Finds distinct projects matching a skill name (case-insensitive).
     * Matches the project's declared skills, and for projects without declared skills
     * falls back to the skills of the project's owner or members.
     */
    @Query("SELECT DISTINCT p FROM Project p " +
            "LEFT JOIN p.skills ps " +
            "LEFT JOIN p.owner o " +
            "LEFT JOIN o.skills os " +
            "LEFT JOIN p.members m " +
            "LEFT JOIN m.developer md " +
            "LEFT JOIN md.skills ms " +
            "WHERE LOWER(ps.name) = LOWER(:skillName) " +
            "OR (SIZE(p.skills) = 0 AND (LOWER(os.name) = LOWER(:skillName) OR LOWER(ms.name) = LOWER(:skillName)))")
    List<Project> findProjectsBySkill(@Param("skillName") String skillName);

    /**
     * Finds distinct projects associated with a developer either as owner or as a project member.
     */
    @Query("SELECT DISTINCT p FROM Project p " +
            "LEFT JOIN p.members m " +
            "WHERE p.owner.developerId = :developerId OR m.developer.developerId = :developerId")
    List<Project> findProjectsByDeveloperId(@Param("developerId") Long developerId);
}
