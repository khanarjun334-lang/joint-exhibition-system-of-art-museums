package com.artmuseum.service;

import com.artmuseum.entity.SysConfig;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

public interface SysConfigService {

    Page<SysConfig> getList(Integer pageNum, Integer pageSize, String configKey);

    SysConfig getByKey(String configKey);

    void create(SysConfig config);

    void update(String configKey, SysConfig config);

    void delete(String configKey);

    String getValue(String configKey, String defaultValue);
}
