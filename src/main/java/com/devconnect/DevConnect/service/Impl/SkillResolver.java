package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Resolves skill names to persisted {@link Skill} entities, deduplicating case-insensitively
 * and creating missing skills on demand.
 */
@Component
public class SkillResolver {

    private static final String DEFAULT_CATEGORY = "General";

    private final SkillRepository skillRepository;

    public SkillResolver(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    public List<Skill> resolveSkills(List<String> skillNames) {
        if (skillNames == null || skillNames.isEmpty()) {
            return new ArrayList<>();
        }

        Map<String, String> uniqueNamesByLower = new LinkedHashMap<>();
        for (String rawName : skillNames) {
            if (rawName == null || rawName.isBlank()) {
                throw new BadRequestException("Skill name must not be blank");
            }
            String trimmed = rawName.trim();
            uniqueNamesByLower.putIfAbsent(trimmed.toLowerCase(Locale.ROOT), trimmed);
        }

        List<Skill> resolved = new ArrayList<>(uniqueNamesByLower.size());
        for (String skillName : uniqueNamesByLower.values()) {
            Skill skill = skillRepository.findByNameIgnoreCase(skillName)
                    .orElseGet(() -> skillRepository.save(new Skill(skillName, DEFAULT_CATEGORY)));
            resolved.add(skill);
        }
        return resolved;
    }
}
