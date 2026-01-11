package com.artmuseum.service;

import com.artmuseum.dto.PageTemplateDTO;
import com.artmuseum.entity.PageTemplate;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;

public interface PageTemplateService extends IService<PageTemplate> {
    IPage<PageTemplate> page(Integer pageNum, Integer pageSize, String type, String keyword);
    List<PageTemplate> listByType(String type);
    void create(PageTemplateDTO dto);
    void update(PageTemplateDTO dto);
}
