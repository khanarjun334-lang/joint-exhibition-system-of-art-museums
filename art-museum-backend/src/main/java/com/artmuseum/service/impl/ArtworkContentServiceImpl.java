package com.artmuseum.service.impl;

import com.artmuseum.dto.ArtworkContentDTO;
import com.artmuseum.entity.Artist;
import com.artmuseum.entity.Artwork;
import com.artmuseum.entity.ArtworkContent;
import com.artmuseum.entity.PageTemplate;
import com.artmuseum.mapper.ArtistMapper;
import com.artmuseum.mapper.ArtworkContentMapper;
import com.artmuseum.mapper.ArtworkMapper;
import com.artmuseum.mapper.PageTemplateMapper;
import com.artmuseum.service.ArtworkContentService;
import com.artmuseum.vo.ArtworkContentVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

@Service
public class ArtworkContentServiceImpl extends ServiceImpl<ArtworkContentMapper, ArtworkContent> implements ArtworkContentService {

    @Autowired
    private ArtworkMapper artworkMapper;

    @Autowired
    private PageTemplateMapper templateMapper;

    @Autowired
    private ArtistMapper artistMapper;

    @Override
    public IPage<ArtworkContentVO> page(Integer pageNum, Integer pageSize, Long artworkId, Integer published) {
        Page<ArtworkContent> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ArtworkContent> wrapper = new LambdaQueryWrapper<>();
        if (artworkId != null) {
            wrapper.eq(ArtworkContent::getArtworkId, artworkId);
        }
        if (published != null) {
            wrapper.eq(ArtworkContent::getPublished, published);
        }
        wrapper.orderByDesc(ArtworkContent::getCreateTime);
        IPage<ArtworkContent> result = page(page, wrapper);
        
        return result.convert(this::toVO);
    }

    @Override
    public ArtworkContentVO getDetailById(Long id) {
        ArtworkContent content = getById(id);
        return content != null ? toVO(content) : null;
    }

    @Override
    public ArtworkContentVO getByArtworkId(Long artworkId) {
        LambdaQueryWrapper<ArtworkContent> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ArtworkContent::getArtworkId, artworkId)
               .eq(ArtworkContent::getPublished, 1)
               .last("LIMIT 1");
        ArtworkContent content = getOne(wrapper);
        return content != null ? toVO(content) : null;
    }

    @Override
    public void create(ArtworkContentDTO dto) {
        ArtworkContent content = new ArtworkContent();
        BeanUtils.copyProperties(dto, content);
        content.setPublished(0);
        content.setCreateTime(LocalDateTime.now());
        content.setUpdateTime(LocalDateTime.now());
        save(content);
    }

    @Override
    public void update(ArtworkContentDTO dto) {
        ArtworkContent content = new ArtworkContent();
        BeanUtils.copyProperties(dto, content);
        content.setUpdateTime(LocalDateTime.now());
        updateById(content);
    }

    @Override
    public void publish(Long id) {
        ArtworkContent content = getById(id);
        if (content != null) {
            content.setPublished(1);
            content.setPublishTime(LocalDateTime.now());
            updateById(content);
        }
    }

    @Override
    public void unpublish(Long id) {
        ArtworkContent content = getById(id);
        if (content != null) {
            content.setPublished(0);
            updateById(content);
        }
    }

    private ArtworkContentVO toVO(ArtworkContent content) {
        ArtworkContentVO vo = new ArtworkContentVO();
        BeanUtils.copyProperties(content, vo);
        
        // 获取艺术品信息
        Artwork artwork = artworkMapper.selectById(content.getArtworkId());
        if (artwork != null) {
            vo.setArtworkName(artwork.getName());
            vo.setArtworkCover(artwork.getCoverImage());
        }
        
        // 获取模板信息
        PageTemplate template = templateMapper.selectById(content.getTemplateId());
        if (template != null) {
            vo.setTemplateName(template.getName());
            vo.setTemplateCode(template.getCode());
        }
        
        // 获取艺术家信息
        if (content.getArtistId() != null) {
            Artist artist = artistMapper.selectById(content.getArtistId());
            if (artist != null) {
                vo.setArtistName(artist.getName());
            }
        }
        
        return vo;
    }
}
