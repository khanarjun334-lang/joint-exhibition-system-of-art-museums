package com.artmuseum.service.impl;

import com.artmuseum.dto.PageTemplateDTO;
import com.artmuseum.entity.PageTemplate;
import com.artmuseum.mapper.PageTemplateMapper;
import com.artmuseum.service.PageTemplateService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import java.util.List;

@Service
public class PageTemplateServiceImpl extends ServiceImpl<PageTemplateMapper, PageTemplate> implements PageTemplateService {

    @Override
    public IPage<PageTemplate> page(Integer pageNum, Integer pageSize, String type, String keyword) {
        LambdaQueryWrapper<PageTemplate> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(type)) {
            wrapper.eq(PageTemplate::getType, type);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.like(PageTemplate::getName, keyword);
        }
        wrapper.orderByAsc(PageTemplate::getSort);
        return page(new Page<>(pageNum, pageSize), wrapper);
    }

    @Override
    public List<PageTemplate> listByType(String type) {
        LambdaQueryWrapper<PageTemplate> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PageTemplate::getType, type)
               .eq(PageTemplate::getStatus, 1)
               .orderByAsc(PageTemplate::getSort);
        return list(wrapper);
    }

    @Override
    public void create(PageTemplateDTO dto) {
        PageTemplate template = new PageTemplate();
        BeanUtils.copyProperties(dto, template);
        template.setStatus(1);
        save(template);
    }

    @Override
    public void update(PageTemplateDTO dto) {
        PageTemplate template = new PageTemplate();
        BeanUtils.copyProperties(dto, template);
        updateById(template);
    }
}
