package com.xdinglu.service;

import com.xdinglu.entity.AdminConfig;
import com.xdinglu.repository.AdminConfigRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdminConfigService {

    private final AdminConfigRepository configRepository;

    public String get(String key, String defaultValue) {
        return configRepository.findByConfigKey(key)
                .map(AdminConfig::getConfigValue)
                .orElse(defaultValue);
    }

    public void set(String key, String value) {
        AdminConfig config = configRepository.findByConfigKey(key)
                .orElseGet(() -> AdminConfig.builder().configKey(key).build());
        config.setConfigValue(value);
        configRepository.save(config);
    }
}
