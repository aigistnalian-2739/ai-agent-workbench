package com.enterprise.workbench.service;

import com.enterprise.workbench.model.KnowledgeChunk;
import com.enterprise.workbench.repository.KnowledgeChunkRepository;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Zero-setup Embedded RAG Retriever backed by H2 (or Oracle/Postgres via JPA).
 * Uses lightweight token-overlap / cosine scoring so demos run with zero external vector DB.
 * In production, swap in a @Profile("postgres") pgvector or @Profile("oracle") Oracle 23ai implementation.
 */
@Service
public class EmbeddedRagService {

    private final KnowledgeChunkRepository chunkRepository;

    public EmbeddedRagService(KnowledgeChunkRepository chunkRepository) {
        this.chunkRepository = chunkRepository;
    }

    public List<KnowledgeChunk> retrieve(String stackSlug, String query, int topK) {
        List<KnowledgeChunk> candidates = chunkRepository.findByStackSlug(stackSlug);
        if (candidates.isEmpty() || query == null || query.isBlank()) {
            return List.of();
        }
        Set<String> queryTokens = tokenize(query);

        return candidates.stream()
                .map(chunk -> Map.entry(chunk, score(queryTokens, tokenize(chunk.getTitle() + " " + chunk.getContent()))))
                .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
                .limit(topK)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    private Set<String> tokenize(String text) {
        return Arrays.stream(text.toLowerCase().split("[^a-z0-9]+"))
                .filter(t -> t.length() > 2)
                .collect(Collectors.toSet());
    }

    private double score(Set<String> qTokens, Set<String> docTokens) {
        if (qTokens.isEmpty() || docTokens.isEmpty()) return 0.0;
        long overlap = qTokens.stream().filter(docTokens::contains).count();
        return (double) overlap / Math.sqrt((double) qTokens.size() * docTokens.size());
    }
}
