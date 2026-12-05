package com.enterprise.workbench.controller;

import com.enterprise.workbench.dto.*;
import com.enterprise.workbench.model.*;
import com.enterprise.workbench.repository.*;
import com.enterprise.workbench.service.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api")
public class WorkbenchController {

    private final TechStackRepository stackRepo;
    private final UserProfileRepository profileRepo;
    private final SkillService skillService;
    private final MultiAgentOrchestrator orchestrator;
    private final ChatRecordRepository chatRecordRepo;

    @Value("${spring.profiles.active:h2}")
    private String activeDbProfile;

    @Value("${workbench.confidentiality-banner:CONFIDENTIAL}")
    private String confidentialityBanner;

    public WorkbenchController(TechStackRepository stackRepo,
                               UserProfileRepository profileRepo,
                               SkillService skillService,
                               MultiAgentOrchestrator orchestrator,
                               ChatRecordRepository chatRecordRepo) {
        this.stackRepo = stackRepo;
        this.profileRepo = profileRepo;
        this.skillService = skillService;
        this.orchestrator = orchestrator;
        this.chatRecordRepo = chatRecordRepo;
    }

    @GetMapping("/meta")
    public Map<String, Object> getMeta() {
        return Map.of(
                "confidentialityBanner", confidentialityBanner,
                "activeDbProfile", activeDbProfile,
                "supportedDbProfiles", List.of("h2 (embedded)", "postgres", "oracle")
        );
    }

    @GetMapping("/stacks")
    public List<TechStack> listStacks() {
        return stackRepo.findAll();
    }

    @GetMapping("/profile")
    public UserProfile getProfile(@RequestParam(defaultValue = "usr-demo-1") String userId) {
        return profileRepo.findById(userId).orElseThrow();
    }

    @PutMapping("/profile")
    public UserProfile updateProfile(@RequestBody UserProfile updated) {
        UserProfile existing = profileRepo.findById(updated.getId()).orElseThrow();
        existing.setDisplayName(updated.getDisplayName());
        existing.setDepartment(updated.getDepartment());
        existing.setRoleTitle(updated.getRoleTitle());
        existing.setDefaultStackSlug(updated.getDefaultStackSlug());
        existing.setPreferredProvider(updated.getPreferredProvider());
        existing.setPreferredModel(updated.getPreferredModel());
        return profileRepo.save(existing);
    }

    @GetMapping("/skills")
    public List<Skill> listSkills(@RequestParam String stackSlug,
                                  @RequestParam(defaultValue = "usr-demo-1") String userId) {
        return skillService.listEffectiveSkills(stackSlug, userId);
    }

    @PostMapping("/skills/fork")
    public Skill saveSkillFork(@RequestBody SkillSaveRequest req) {
        return skillService.saveUserFork(req);
    }

    @DeleteMapping("/skills/fork")
    public Skill resetSkillFork(@RequestParam String stackSlug,
                                @RequestParam String slug,
                                @RequestParam(defaultValue = "usr-demo-1") String userId) {
        return skillService.resetToOrgBaseline(stackSlug, slug, userId);
    }

    @PostMapping("/chat")
    public ChatResponse chat(@RequestBody ChatRequest req) {
        return orchestrator.execute(req);
    }

    @GetMapping("/chat/history")
    public List<ChatRecord> history(@RequestParam String stackSlug,
                                    @RequestParam(defaultValue = "usr-demo-1") String userId) {
        return chatRecordRepo.findTop20ByUserIdAndStackSlugOrderByCreatedAtDesc(userId, stackSlug);
    }
}
