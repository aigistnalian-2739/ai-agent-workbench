package com.enterprise.workbench.config;

import com.enterprise.workbench.model.*;
import com.enterprise.workbench.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.nio.file.*;
import java.util.*;

@Component
public class DataSeeder implements CommandLineRunner {

    private final TechStackRepository stackRepo;
    private final UserProfileRepository profileRepo;
    private final SkillRepository skillRepo;
    private final KnowledgeChunkRepository chunkRepo;

    @Value("${workbench.skills-directory:../skills}")
    private String skillsDir;

    public DataSeeder(TechStackRepository stackRepo,
                      UserProfileRepository profileRepo,
                      SkillRepository skillRepo,
                      KnowledgeChunkRepository chunkRepo) {
        this.stackRepo = stackRepo;
        this.profileRepo = profileRepo;
        this.skillRepo = skillRepo;
        this.chunkRepo = chunkRepo;
    }

    @Override
    public void run(String... args) throws Exception {
        seedStacks();
        seedDefaultProfile();
        seedOrgSkillsFromDisk();
        seedEmbeddedRagKnowledge();
    }

    private void seedStacks() {
        if (stackRepo.count() > 0) return;
        stackRepo.saveAll(List.of(
                new TechStack("stk-java", "java", "Java / Spring Boot",
                        "Enterprise Java 21, Spring Boot 3.x, Microservices & JPA",
                        "CONFIDENTIAL GUARDRAIL: Follow corporate Java 21 / Spring Boot 3.4 standards. Never output hardcoded credentials."),
                new TechStack("stk-python", "python", "Python / FastAPI",
                        "Python 3.12, FastAPI, Pydantic v2, Data Pipelines & AI Services",
                        "CONFIDENTIAL GUARDRAIL: Follow corporate Python typing, security, and dependency pinning standards."),
                new TechStack("stk-mainframe", "ibm-mainframe", "IBM Mainframe",
                        "Enterprise COBOL, CICS, JCL, DB2 & Legacy Modernization",
                        "CONFIDENTIAL GUARDRAIL: Treat all COBOL copybooks and CICS schemas as strictly confidential. Preserve financial decimal precision."),
                new TechStack("stk-cloud", "cloud", "Cloud / Kubernetes",
                        "Kubernetes, Docker, Terraform, Zero-Trust & DevSecOps",
                        "CONFIDENTIAL GUARDRAIL: Enforce least-privilege IAM, non-root containers, and encrypted transport.")
        ));
    }

    private void seedDefaultProfile() {
        if (profileRepo.count() > 0) return;
        profileRepo.save(new UserProfile(
                "usr-demo-1",
                "architect@enterprise.internal",
                "Principal Architect",
                "Enterprise Engineering",
                "Technical Architect",
                "java",
                "demo",
                "gpt-4o-mini"
        ));
    }

    private void seedOrgSkillsFromDisk() {
        if (skillRepo.count() > 0) return;
        Path base = Paths.get(skillsDir).toAbsolutePath().normalize();
        if (!Files.exists(base)) {
            seedFallbackSkills();
            return;
        }
        try (var stream = Files.walk(base, 3)) {
            stream.filter(p -> p.toString().endsWith(".md")).forEach(this::loadSkillFile);
        } catch (Exception e) {
            seedFallbackSkills();
        }
    }

    private void loadSkillFile(Path path) {
        try {
            String raw = Files.readString(path);
            String stackSlug = path.getParent().getFileName().toString();
            String fileName = path.getFileName().toString().replace(".md", "");

            Map<String, String> meta = parseSimpleFrontmatter(raw);
            Skill s = new Skill();
            s.setId("org-" + stackSlug + "-" + fileName);
            s.setStackSlug(meta.getOrDefault("stack", stackSlug));
            s.setSlug(meta.getOrDefault("id", stackSlug + "-" + fileName));
            s.setName(meta.getOrDefault("name", fileName));
            s.setScope("ORG");
            s.setAgentRole(meta.getOrDefault("agent_role", "SUPERVISOR"));
            s.setSubAgentSlugs(meta.getOrDefault("sub_agents", ""));
            s.setAllowedTools(meta.getOrDefault("tools", ""));
            s.setMarkdownContent(raw);
            s.setVersion(1);
            skillRepo.save(s);
        } catch (Exception ignored) {}
    }

    private Map<String, String> parseSimpleFrontmatter(String raw) {
        Map<String, String> map = new HashMap<>();
        if (!raw.startsWith("---")) return map;
        int end = raw.indexOf("---", 3);
        if (end < 0) return map;
        String fm = raw.substring(3, end);
        String currentListKey = null;
        List<String> listBuf = new ArrayList<>();

        for (String line : fm.split("\r?\n")) {
            String trimmed = line.trim();
            if (trimmed.isEmpty()) continue;
            if (trimmed.startsWith("- ") && currentListKey != null) {
                listBuf.add(trimmed.substring(2).trim());
                map.put(currentListKey, String.join(",", listBuf));
            } else if (trimmed.contains(":")) {
                currentListKey = null;
                listBuf.clear();
                int idx = trimmed.indexOf(":");
                String k = trimmed.substring(0, idx).trim();
                String v = trimmed.substring(idx + 1).trim();
                if (v.isEmpty() || v.equals("[]")) {
                    currentListKey = k;
                    map.put(k, "");
                } else {
                    map.put(k, v);
                }
            }
        }
        return map;
    }

    private void seedFallbackSkills() {
        Skill s = new Skill();
        s.setId("org-java-default");
        s.setStackSlug("java");
        s.setSlug("java-spring-boot-migrator");
        s.setName("Spring Boot 3.x Migrator");
        s.setScope("ORG");
        s.setAgentRole("SUPERVISOR");
        s.setMarkdownContent("# Objective\nAssist with Java 21 and Spring Boot 3.4 architecture and migrations.");
        skillRepo.save(s);
    }

    private void seedEmbeddedRagKnowledge() {
        if (chunkRepo.count() > 0) return;
        chunkRepo.saveAll(List.of(
                new KnowledgeChunk("rag-1", "java", "Enterprise Spring Boot 3.4 Standard",
                        "All microservices must target Java 21 LTS, use Jakarta EE namespaces, constructor injection, and OpenTelemetry tracing.",
                        "internal-wiki/java-standards-v3"),
                new KnowledgeChunk("rag-2", "java", "Database Portability Guideline",
                        "Use ANSI-compatible JPA entities so local H2 demos migrate cleanly to Oracle 19c/23ai or PostgreSQL without code changes.",
                        "internal-wiki/db-portability"),
                new KnowledgeChunk("rag-3", "python", "FastAPI Security Baseline",
                        "Validate all inbound payloads with Pydantic v2 models, pin dependencies in lockfiles, and run mypy/ruff in CI.",
                        "internal-wiki/python-fastapi-sec"),
                new KnowledgeChunk("rag-4", "ibm-mainframe", "COBOL to Java Precision Mapping",
                        "Map PIC S9(n)V99 COMP-3 packed decimal fields strictly to Java BigDecimal with RoundingMode.HALF_UP to prevent financial drift.",
                        "internal-wiki/mainframe-modernization"),
                new KnowledgeChunk("rag-5", "ibm-mainframe", "CICS Commarea Decomposition",
                        "Document all DFHCOMMAREA input/output layouts before exposing CICS programs as REST APIs via z/OS Connect or Spring Boot.",
                        "internal-wiki/cics-api-patterns"),
                new KnowledgeChunk("rag-6", "cloud", "Kubernetes Pod Security Standard",
                        "All production workloads must set runAsNonRoot: true, drop ALL Linux capabilities, and define liveness/readiness probes.",
                        "internal-wiki/k8s-sec-baseline")
        ));
    }
}
