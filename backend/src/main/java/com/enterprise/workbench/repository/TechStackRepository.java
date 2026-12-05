package com.enterprise.workbench.repository;

import com.enterprise.workbench.model.TechStack;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface TechStackRepository extends JpaRepository<TechStack, String> {
    Optional<TechStack> findBySlug(String slug);
}
