package com.enterprise.workbench.service;

import com.enterprise.workbench.dto.ChatRequest;
import com.enterprise.workbench.dto.ChatResponse;
import com.enterprise.workbench.dto.TraceStep;
import com.enterprise.workbench.model.*;
import com.enterprise.workbench.repository.ChatRecordRepository;
import com.enterprise.workbench.repository.TechStackRepository;
import com.enterprise.workbench.repository.UserProfileRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class MultiAgentOrchestrator {

    private final TechStackRepository stackRepository;
    private final UserProfileRepository profileRepository;
    private final SkillService skillService;
    private final EmbeddedRagService ragService;
    private final LlmClientService llmClient;
    private final ChatRecordRepository chatRecordRepository;
    private final ObjectMapper objectMapper;

    @Value("${workbench.orchestrator.rag-top-k:3}")
    private int ragTopK;

    public MultiAgentOrchestrator(TechStackRepository stackRepository,
                                  UserProfileRepository profileRepository,
                                  SkillService skillService,
                                  EmbeddedRagService ragService,
                                  LlmClientService llmClient,
                                  ChatRecordRepository chatRecordRepository,
                                  ObjectMapper objectMapper) {
        this.stackRepository = stackRepository;
        this.profileRepository = profileRepository;
        this.skillService = skillService;
        this.ragService = ragService;
        this.llmClient = llmClient;
        this.chatRecordRepository = chatRecordRepository;
        this.objectMapper = objectMapper;
    }

    public ChatResponse execute(ChatRequest req) {
        String userId = (req.userId() == null || req.userId().isBlank()) ? "usr-demo-1" : req.userId();
        UserProfile profile = profileRepository.findById(userId).orElse(null);
        TechStack stack = stackRepository.findBySlug(req.stackSlug())
                .orElseThrow(() -> new IllegalArgumentException("Unknown stack: " + req.stackSlug()));
        Skill primarySkill = skillService.resolveSkill(req.stackSlug(), req.skillSlug(), userId);

        String providerPref = profile != null ? profile.getPreferredProvider() : "demo";
        String modelPref = profile != null ? profile.getPreferredModel() : null;
        String effectiveProvider = llmClient.getEffectiveProvider(providerPref);

        List<TraceStep> traces = new ArrayList<>();

        traces.add(new TraceStep(
                "SKILL_RESOLVED",
                primarySkill.getName(),
                "Loaded " + primarySkill.getScope() + " skill v" + primarySkill.getVersion() + " for stack [" + stack.getDisplayName() + "]",
                4,
                "SUCCESS"
        ));

        StringBuilder ragContext = new StringBuilder();
        if (req.enableRag()) {
            long t0 = System.currentTimeMillis();
            List<KnowledgeChunk> chunks = ragService.retrieve(req.stackSlug(), req.prompt(), ragTopK);
            long dt = Math.max(1, System.currentTimeMillis() - t0);
            if (!chunks.isEmpty()) {
                ragContext.append("\n\n### Enterprise Reference Context (Embedded RAG):\n");
                for (KnowledgeChunk c : chunks) {
                    ragContext.append("- **").append(c.getTitle()).append("** (").append(c.getSourceRef()).append("): ")
                              .append(c.getContent()).append("\n");
                }
            }
            traces.add(new TraceStep(
                    "EMBEDDED_RAG",
                    "LocalRagRetriever",
                    "Retrieved " + chunks.size() + " stack knowledge chunk(s): " +
                            chunks.stream().map(KnowledgeChunk::getTitle).collect(Collectors.joining(", ")),
                    dt,
                    "SUCCESS"
            ));
        }

        StringBuilder subAgentFindings = new StringBuilder();
        if (req.enableMultiAgent() && primarySkill.getSubAgentSlugs() != null && !primarySkill.getSubAgentSlugs().isBlank()) {
            String[] subSlugs = primarySkill.getSubAgentSlugs().split(",");
            for (String rawSlug : subSlugs) {
                String subSlug = rawSlug.trim();
                if (subSlug.isEmpty()) continue;
                try {
                    Skill subSkill = skillService.resolveSkill(req.stackSlug(), subSlug, userId);
                    long t0 = System.currentTimeMillis();
                    String subSystem = stack.getSystemPreamble() + "\n\n" + subSkill.getMarkdownContent() + ragContext;
                    String subOut = llmClient.complete(
                            providerPref,
                            modelPref,
                            subSystem,
                            "As specialist sub-agent (" + subSkill.getName() + "), provide concise findings for: " + req.prompt(),
                            subSkill.getName()
                    );
                    long dt = Math.max(12, System.currentTimeMillis() - t0);
                    subAgentFindings.append("\n\n#### Sub-Agent Output: ").append(subSkill.getName()).append("\n").append(subOut);
                    traces.add(new TraceStep(
                            "SUB_AGENT",
                            subSkill.getName(),
                            "Delegated task to " + subSkill.getSlug() + " (" + subSkill.getScope() + ")",
                            dt,
                            "SUCCESS"
                    ));
                } catch (Exception ex) {
                    traces.add(new TraceStep("SUB_AGENT", subSlug, "Skipped: " + ex.getMessage(), 1, "SKIPPED"));
                }
            }
        }

        long t0 = System.currentTimeMillis();
        String finalSystemPrompt = stack.getSystemPreamble() + "\n\n" + primarySkill.getMarkdownContent() + ragContext;
        String finalUserPrompt = req.prompt();
        if (!subAgentFindings.isEmpty()) {
            finalUserPrompt += "\n\nIncorporate the following specialist sub-agent findings into a single cohesive response:" + subAgentFindings;
        }
        String finalAnswer = llmClient.complete(providerPref, modelPref, finalSystemPrompt, finalUserPrompt, primarySkill.getName());
        long dt = Math.max(15, System.currentTimeMillis() - t0);

        traces.add(new TraceStep(
                "SUPERVISOR_SYNTHESIS",
                primarySkill.getName(),
                "Synthesized final response via [" + effectiveProvider + "]",
                dt,
                "SUCCESS"
        ));

        ChatRecord record = new ChatRecord();
        record.setId("chat-" + UUID.randomUUID().toString().substring(0, 8));
        record.setUserId(userId);
        record.setStackSlug(req.stackSlug());
        record.setSkillSlug(primarySkill.getSlug());
        record.setUserPrompt(req.prompt());
        record.setAssistantResponse(finalAnswer);
        try {
            record.setTraceJson(objectMapper.writeValueAsString(traces));
        } catch (Exception ignored) {}
        chatRecordRepository.save(record);

        return new ChatResponse(
                record.getId(),
                primarySkill.getName(),
                primarySkill.getScope(),
                effectiveProvider,
                finalAnswer,
                traces
        );
    }
}
