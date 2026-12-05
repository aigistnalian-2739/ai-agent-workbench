package com.enterprise.workbench.service;

import com.enterprise.workbench.dto.SkillSaveRequest;
import com.enterprise.workbench.model.Skill;
import com.enterprise.workbench.repository.SkillRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;

@Service
public class SkillService {

    private final SkillRepository skillRepository;

    public SkillService(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    public List<Skill> listEffectiveSkills(String stackSlug, String userId) {
        List<Skill> all = skillRepository.findByStackSlugOrderByScopeAscNameAsc(stackSlug);
        Map<String, Skill> resolved = new LinkedHashMap<>();

        for (Skill s : all) {
            if ("ORG".equals(s.getScope())) {
                resolved.put(s.getSlug(), s);
            }
        }
        for (Skill s : all) {
            if ("USER".equals(s.getScope()) && Objects.equals(userId, s.getOwnerUserId())) {
                resolved.put(s.getSlug(), s);
            }
        }
        return new ArrayList<>(resolved.values());
    }

    public Skill resolveSkill(String stackSlug, String slug, String userId) {
        return skillRepository.findByStackSlugAndSlugAndScopeAndOwnerUserId(stackSlug, slug, "USER", userId)
                .or(() -> skillRepository.findByStackSlugAndSlugAndScope(stackSlug, slug, "ORG"))
                .orElseThrow(() -> new IllegalArgumentException("Skill not found: " + slug));
    }

    public Skill saveUserFork(SkillSaveRequest req) {
        Optional<Skill> existingFork = skillRepository.findByStackSlugAndSlugAndScopeAndOwnerUserId(
                req.stackSlug(), req.slug(), "USER", req.userId());

        Skill fork = existingFork.orElseGet(() -> {
            Skill s = new Skill();
            s.setId("fork-" + UUID.randomUUID().toString().substring(0, 8));
            s.setStackSlug(req.stackSlug());
            s.setSlug(req.slug());
            s.setScope("USER");
            s.setOwnerUserId(req.userId());
            skillRepository.findByStackSlugAndSlugAndScope(req.stackSlug(), req.slug(), "ORG")
                    .ifPresent(org -> s.setParentSkillId(org.getId()));
            s.setVersion(1);
            return s;
        });

        fork.setName(req.name());
        fork.setAgentRole(req.agentRole() != null ? req.agentRole() : "SUPERVISOR");
        fork.setSubAgentSlugs(req.subAgentSlugs() != null ? req.subAgentSlugs() : "");
        fork.setAllowedTools(req.allowedTools() != null ? req.allowedTools() : "");
        fork.setMarkdownContent(req.markdownContent());
        if (existingFork.isPresent()) {
            fork.setVersion(fork.getVersion() + 1);
        }
        fork.setUpdatedAt(Instant.now());
        return skillRepository.save(fork);
    }

    public Skill resetToOrgBaseline(String stackSlug, String slug, String userId) {
        skillRepository.findByStackSlugAndSlugAndScopeAndOwnerUserId(stackSlug, slug, "USER", userId)
                .ifPresent(skillRepository::delete);
        return skillRepository.findByStackSlugAndSlugAndScope(stackSlug, slug, "ORG")
                .orElseThrow(() -> new IllegalArgumentException("Org baseline not found: " + slug));
    }
}
