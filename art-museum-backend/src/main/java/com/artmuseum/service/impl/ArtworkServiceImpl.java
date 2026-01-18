package com.artmuseum.service.impl;

import cn.hutool.json.JSONUtil;
import com.artmuseum.common.exception.BusinessException;
import com.artmuseum.common.result.ResultCode;
import com.artmuseum.common.utils.DataScopeContext;
import com.artmuseum.dto.ArtworkDTO;
import com.artmuseum.entity.Artwork;
import com.artmuseum.entity.ArtMuseum;
import com.artmuseum.entity.Category;
import com.artmuseum.mapper.ArtMuseumMapper;
import com.artmuseum.mapper.ArtworkMapper;
import com.artmuseum.mapper.CategoryMapper;
import com.artmuseum.service.ArtworkService;
import com.artmuseum.service.SysFileService;
import com.artmuseum.vo.ArtworkVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 艺术品服务实现类
 */
@Slf4j
@Service
public class ArtworkServiceImpl implements ArtworkService {

    @Autowired
    private ArtworkMapper artworkMapper;

    @Autowired
    private ArtMuseumMapper artMuseumMapper;

    @Autowired
    private CategoryMapper categoryMapper;

    @Autowired
    private SysFileService sysFileService;

    @Override
    public IPage<ArtworkVO> page(Integer pageNum, Integer pageSize, String name, Long museumId, Long categoryId) {
        Page<Artwork> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Artwork> wrapper = new LambdaQueryWrapper<>();
        
        // 应用数据范围过滤
        if (!DataScopeContext.isSkipFilter()) {
            Long scopeMuseumId = DataScopeContext.getMuseumId();
            if (scopeMuseumId != null) {
                wrapper.eq(Artwork::getMuseumId, scopeMuseumId);
            }
        }
        
        if (StringUtils.hasText(name)) {
            wrapper.like(Artwork::getName, name);
        }
        if (museumId != null) {
            wrapper.eq(Artwork::getMuseumId, museumId);
        }
        if (categoryId != null) {
            wrapper.eq(Artwork::getCategoryId, categoryId);
        }
        wrapper.orderByDesc(Artwork::getCreateTime);
        IPage<Artwork> artworkPage = artworkMapper.selectPage(page, wrapper);
        return artworkPage.convert(this::toVO);
    }

    @Override
    public ArtworkVO getById(Long id) {
        Artwork artwork = artworkMapper.selectById(id);
        if (artwork == null) {
            throw new BusinessException(ResultCode.ARTWORK_NOT_FOUND);
        }
        // 增加浏览次数
        artworkMapper.incrementViewCount(id);
        artwork.setViewCount(artwork.getViewCount() + 1);
        
        ArtworkVO vo = toVO(artwork);
        // 获取相关艺术品推荐
        vo.setRelatedArtworks(getRelatedArtworks(artwork));
        
        return vo;
    }
    
    /**
     * 获取相关艺术品推荐
     * 推荐逻辑：同一美术馆、同一分类、同一作者的其他艺术品
     */
    private List<ArtworkVO> getRelatedArtworks(Artwork artwork) {
        LambdaQueryWrapper<Artwork> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Artwork::getStatus, 1);
        wrapper.ne(Artwork::getId, artwork.getId());
        
        // 优先推荐同一作者的作品
        if (StringUtils.hasText(artwork.getAuthor())) {
            wrapper.eq(Artwork::getAuthor, artwork.getAuthor());
        } else if (artwork.getCategoryId() != null) {
            // 其次推荐同一分类的作品
            wrapper.eq(Artwork::getCategoryId, artwork.getCategoryId());
        } else if (artwork.getMuseumId() != null) {
            // 最后推荐同一美术馆的作品
            wrapper.eq(Artwork::getMuseumId, artwork.getMuseumId());
        }
        
        wrapper.orderByDesc(Artwork::getViewCount);
        wrapper.last("LIMIT 6");
        
        List<Artwork> artworks = artworkMapper.selectList(wrapper);
        return artworks.stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void create(ArtworkDTO dto) {
        // 自动设置museumId（美术馆管理员/员工）
        if (!DataScopeContext.isSkipFilter()) {
            Long museumId = DataScopeContext.getMuseumId();
            if (museumId != null) {
                dto.setMuseumId(museumId);
            }
        }
        
        Artwork artwork = new Artwork();
        BeanUtils.copyProperties(dto, artwork);
        artwork.setViewCount(0);
        if (artwork.getStatus() == null) {
            artwork.setStatus(1);
        }
        artworkMapper.insert(artwork);
        
        // 将关联的图片标记为正式文件
        markFilesAsOfficial(dto);
    }

    @Override
    @Transactional
    public void update(ArtworkDTO dto) {
        Artwork artwork = artworkMapper.selectById(dto.getId());
        if (artwork == null) {
            throw new BusinessException(ResultCode.ARTWORK_NOT_FOUND);
        }
        
        // 数据权限检查：美术馆管理员/员工只能修改本馆艺术品
        if (!DataScopeContext.isSkipFilter()) {
            Long museumId = DataScopeContext.getMuseumId();
            if (museumId != null && !museumId.equals(artwork.getMuseumId())) {
                throw new BusinessException(ResultCode.NO_PERMISSION);
            }
        }
        
        BeanUtils.copyProperties(dto, artwork);
        artworkMapper.updateById(artwork);
        
        // 将新上传的图片标记为正式文件
        markFilesAsOfficial(dto);
    }
    
    /**
     * 将艺术品关联的图片标记为正式文件
     */
    private void markFilesAsOfficial(ArtworkDTO dto) {
        List<String> imageUrls = new ArrayList<>();
        
        // 添加封面图片
        if (StringUtils.hasText(dto.getCoverImage())) {
            imageUrls.add(dto.getCoverImage());
        }
        
        // 添加艺术品图片列表
        if (StringUtils.hasText(dto.getImages())) {
            try {
                List<String> images = JSONUtil.toList(dto.getImages(), String.class);
                if (images != null && !images.isEmpty()) {
                    imageUrls.addAll(images);
                }
            } catch (Exception e) {
                log.error("解析图片列表失败: {}", dto.getImages(), e);
            }
        }
        
        // 标记为正式文件
        if (!imageUrls.isEmpty()) {
            log.info("标记艺术品 {} 的 {} 个图片为正式文件", dto.getName(), imageUrls.size());
            sysFileService.markAsOfficial(imageUrls);
        }
    }

    @Override
    public void delete(Long id) {
        Artwork artwork = artworkMapper.selectById(id);
        if (artwork == null) {
            throw new BusinessException(ResultCode.ARTWORK_NOT_FOUND);
        }
        
        // 数据权限检查：美术馆管理员/员工只能删除本馆艺术品
        if (!DataScopeContext.isSkipFilter()) {
            Long museumId = DataScopeContext.getMuseumId();
            if (museumId != null && !museumId.equals(artwork.getMuseumId())) {
                throw new BusinessException(ResultCode.NO_PERMISSION);
            }
        }
        
        // 检查是否被展览引用
        int count = artworkMapper.countExhibitionByArtworkId(id);
        if (count > 0) {
            throw new BusinessException(ResultCode.ARTWORK_IN_EXHIBITION);
        }
        artworkMapper.deleteById(id);
    }

    @Override
    public IPage<ArtworkVO> search(Integer pageNum, Integer pageSize, String keyword) {
        Page<Artwork> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Artwork> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Artwork::getName, keyword)
                    .or().like(Artwork::getDescription, keyword)
                    .or().like(Artwork::getAuthor, keyword));
        }
        wrapper.eq(Artwork::getStatus, 1);
        wrapper.orderByDesc(Artwork::getViewCount);
        IPage<Artwork> artworkPage = artworkMapper.selectPage(page, wrapper);
        return artworkPage.convert(this::toVO);
    }

    @Override
    public List<ArtworkVO> ranking(Integer limit) {
        if (limit == null || limit <= 0) {
            limit = 10;
        }
        LambdaQueryWrapper<Artwork> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Artwork::getStatus, 1);
        wrapper.orderByDesc(Artwork::getViewCount);
        wrapper.last("LIMIT " + limit);
        List<Artwork> artworks = artworkMapper.selectList(wrapper);
        return artworks.stream().map(this::toVO).collect(Collectors.toList());
    }

    private ArtworkVO toVO(Artwork artwork) {
        ArtworkVO vo = new ArtworkVO();
        BeanUtils.copyProperties(artwork, vo);
        // 获取美术馆名称
        if (artwork.getMuseumId() != null) {
            ArtMuseum museum = artMuseumMapper.selectById(artwork.getMuseumId());
            if (museum != null) {
                vo.setMuseumName(museum.getName());
            }
        }
        // 获取分类名称
        if (artwork.getCategoryId() != null) {
            Category category = categoryMapper.selectById(artwork.getCategoryId());
            if (category != null) {
                vo.setCategoryName(category.getName());
            }
        }
        return vo;
    }
}
