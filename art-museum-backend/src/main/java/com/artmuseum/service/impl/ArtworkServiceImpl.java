package com.artmuseum.service.impl;

import com.artmuseum.common.exception.BusinessException;
import com.artmuseum.common.result.ResultCode;
import com.artmuseum.dto.ArtworkDTO;
import com.artmuseum.entity.Artwork;
import com.artmuseum.entity.ArtMuseum;
import com.artmuseum.entity.Category;
import com.artmuseum.mapper.ArtMuseumMapper;
import com.artmuseum.mapper.ArtworkMapper;
import com.artmuseum.mapper.CategoryMapper;
import com.artmuseum.service.ArtworkService;
import com.artmuseum.vo.ArtworkVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 艺术品服务实现类
 */
@Service
public class ArtworkServiceImpl implements ArtworkService {

    @Autowired
    private ArtworkMapper artworkMapper;

    @Autowired
    private ArtMuseumMapper artMuseumMapper;

    @Autowired
    private CategoryMapper categoryMapper;

    @Override
    public IPage<ArtworkVO> page(Integer pageNum, Integer pageSize, String name, Long museumId, Long categoryId) {
        Page<Artwork> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Artwork> wrapper = new LambdaQueryWrapper<>();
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
        return toVO(artwork);
    }

    @Override
    public void create(ArtworkDTO dto) {
        Artwork artwork = new Artwork();
        BeanUtils.copyProperties(dto, artwork);
        artwork.setViewCount(0);
        if (artwork.getStatus() == null) {
            artwork.setStatus(1);
        }
        artworkMapper.insert(artwork);
    }

    @Override
    public void update(ArtworkDTO dto) {
        Artwork artwork = artworkMapper.selectById(dto.getId());
        if (artwork == null) {
            throw new BusinessException(ResultCode.ARTWORK_NOT_FOUND);
        }
        BeanUtils.copyProperties(dto, artwork);
        artworkMapper.updateById(artwork);
    }

    @Override
    public void delete(Long id) {
        Artwork artwork = artworkMapper.selectById(id);
        if (artwork == null) {
            throw new BusinessException(ResultCode.ARTWORK_NOT_FOUND);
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
