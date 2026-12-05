package com.enterprise.workbench.repository;

import com.enterprise.workbench.model.KnowledgeChunk;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface KnowledgeChunkRepository extends JpaRepository<KnowledgeChunk, String> {
    List<KnowledgeChunk> findByStackSlug(String stackSlug);
}
