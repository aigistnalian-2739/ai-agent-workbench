package com.enterprise.workbench.repository;

import com.enterprise.workbench.model.ChatRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ChatRecordRepository extends JpaRepository<ChatRecord, String> {
    List<ChatRecord> findTop20ByUserIdAndStackSlugOrderByCreatedAtDesc(String userId, String stackSlug);
}
