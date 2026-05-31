package com.xdinglu.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.xdinglu.entity.AdminConfig;
import com.xdinglu.mapper.AdminConfigMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdminConfigService {

    private final AdminConfigMapper configMapper;

    public String get(String key, String defaultValue) {
        AdminConfig config = configMapper.selectOne(
                Wrappers.<AdminConfig>lambdaQuery().eq(AdminConfig::getConfigKey, key));
        return config != null ? config.getConfigValue() : defaultValue;
    }

    public void set(String key, String value) {
        AdminConfig config = configMapper.selectOne(
                Wrappers.<AdminConfig>lambdaQuery().eq(AdminConfig::getConfigKey, key));
        if (config == null) {
            config = AdminConfig.builder()
                    .configKey(key)
                    .configValue(value)
                    .build();
            configMapper.insert(config);
        } else {
            config.setConfigValue(value);
            configMapper.updateById(config);
        }
    }
}
