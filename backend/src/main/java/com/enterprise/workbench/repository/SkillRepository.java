package com.enterprise.workbench.repository;

import com.enterprise.workbench.model.Skill;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface SkillRepository extends JpaRepository<Skill, String> {
    List<Skill> findByStackSlugOrderByScopeAscNameAsc(String stackSlug);
    Optional<Skill> findByStackSlugAndSlugAndScopeAndOwnerUserId(String stackSlug, String slug, String scope, String ownerUserId);
    Optional<Skill> findByStackSlugAndSlugAndScope(String stackSlug, String slug, String scope);
}
