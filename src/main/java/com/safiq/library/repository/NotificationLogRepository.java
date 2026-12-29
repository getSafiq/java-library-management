package com.safiq.library.repository;

import com.safiq.library.domain.NotificationLog;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationLogRepository extends JpaRepository<NotificationLog, UUID> {
  List<NotificationLog> findAllByOrderBySentAtDesc();
}
