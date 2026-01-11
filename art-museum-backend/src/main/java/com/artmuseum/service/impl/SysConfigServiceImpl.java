package com.artmuseum.service.impl;

import com.artmuseum.common.exception.BusinessException;
import com.artmuseum.entity.SysConfig;
import com.artmuseum.mapper.SysConfigMapper;
import com.artmuseum.service.SysConfigService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class SysConfigServiceImpl implements SysConfigService {

    @Autowired
    private SysConfigMapper configMapper;

    @Override
    public Page<SysConfig> getList(Integer pageNum, Integer pageSize, String configKey) {
        Page<SysConfig> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SysConfig> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(configKey)) {
            wrapper.like(SysConfig::getConfigKey, configKey);
        }
        wrapper.orderByAsc(SysConfig::getConfigKey);
        return configMapper.selectPage(page, wrapper);
    }

    @Override
    public SysConfig getByKey(String configKey) {
        return configMapper.selectOne(
            new LambdaQueryWrapper<SysConfig>()
                .eq(SysConfig::getConfigKey, configKey)
        );
    }

    @Override
    public void create(SysConfig config) {
        SysConfig existing = getByKey(config.getConfigKey());
        if (existing != null) {
            throw new BusinessException("配置键已存在");
        }
        configMapper.insert(config);
    }

    @Override
    public void update(String configKey, SysConfig config) {
        SysConfig existing = getByKey(configKey);
        if (existing == null) {
            throw new BusinessException("配置不存在");
        }
        existing.setConfigValue(config.getConfigValue());
        existing.setConfigType(config.getConfigType());
        existing.setDescription(config.getDescription());
        configMapper.updateById(existing);
    }

    @Override
    public void delete(String configKey) {
        SysConfig existing = getByKey(configKey);
        if (existing == null) {
            throw new BusinessException("配置不存在");
        }
        configMapper.deleteById(existing.getId());
    }

    @Override
    public String getValue(String configKey, String defaultValue) {
        SysConfig config = getByKey(configKey);
        return config != null ? config.getConfigValue() : defaultValue;
    }
}
