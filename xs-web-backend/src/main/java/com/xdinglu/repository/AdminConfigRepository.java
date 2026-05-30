package com.xdinglu.repository;

import com.xdinglu.entity.AdminConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface AdminConfigRepository extends JpaRepository<AdminConfig, Long> {
    Optional<AdminConfig> findByConfigKey(String configKey);
}
