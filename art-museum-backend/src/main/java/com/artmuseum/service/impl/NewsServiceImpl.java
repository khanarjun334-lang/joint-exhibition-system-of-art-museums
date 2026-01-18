package com.artmuseum.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.artmuseum.common.exception.BusinessException;
import com.artmuseum.common.result.ResultCode;
import com.artmuseum.common.utils.DataScopeContext;
import com.artmuseum.dto.NewsDTO;
import com.artmuseum.entity.ArtMuseum;
import com.artmuseum.entity.Artwork;
import com.artmuseum.entity.Exhibition;
import com.artmuseum.entity.News;
import com.artmuseum.mapper.ArtMuseumMapper;
import com.artmuseum.mapper.ArtworkMapper;
import com.artmuseum.mapper.ExhibitionMapper;
import com.artmuseum.mapper.NewsMapper;
import com.artmuseum.service.NewsService;
import com.artmuseum.vo.NewsVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 新闻服务实现类
 */
@Service
public class NewsServiceImpl implements NewsService {

    @Autowired
    private NewsMapper newsMapper;

    @Autowired
    private ArtMuseumMapper artMuseumMapper;

    @Autowired
    private ExhibitionMapper exhibitionMapper;

    @Autowired
    private ArtworkMapper artworkMapper;

    @Override
    public IPage<NewsVO> page(Integer pageNum, Integer pageSize, String category, Integer status, String keyword) {
        Page<News> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<News> wrapper = new LambdaQueryWrapper<>();
        
        // 应用数据范围过滤
        if (!DataScopeContext.isSkipFilter()) {
            Long museumId = DataScopeContext.getMuseumId();
            if (museumId != null) {
                wrapper.eq(News::getMuseumId, museumId);
            }
        }
        
        if (category != null && !category.isEmpty()) {
            wrapper.eq(News::getCategory, category);
        }
        if (status != null) {
            wrapper.eq(News::getStatus, status);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(News::getTitle, keyword)
                    .or().like(News::getSubtitle, keyword)
                    .or().like(News::getSummary, keyword));
        }
        
        wrapper.orderByDesc(News::getIsTop)
                .orderByDesc(News::getPublishTime)
                .orderByDesc(News::getCreateTime);
        
        IPage<News> newsPage = newsMapper.selectPage(page, wrapper);
        return newsPage.convert(this::toVO);
    }

    @Override
    public IPage<NewsVO> getPublishedNews(Integer pageNum, Integer pageSize, String category) {
        Page<News> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<News> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(News::getStatus, 1); // 已发布
        
        if (category != null && !category.isEmpty()) {
            wrapper.eq(News::getCategory, category);
        }
        
        wrapper.orderByDesc(News::getIsTop)
                .orderByDesc(News::getPublishTime);
        
        IPage<News> newsPage = newsMapper.selectPage(page, wrapper);
        return newsPage.convert(this::toVO);
    }

    @Override
    public List<NewsVO> getFeaturedNews(Integer limit) {
        LambdaQueryWrapper<News> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(News::getStatus, 1) // 已发布
                .eq(News::getIsFeatured, 1) // 精选
                .orderByDesc(News::getPublishTime)
                .last("LIMIT " + limit);
        
        return newsMapper.selectList(wrapper).stream()
                .map(this::toVO)
                .collect(Collectors.toList());
    }

    @Override
    public NewsVO getById(Long id) {
        News news = newsMapper.selectById(id);
        if (news == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        return toVO(news);
    }

    @Override
    public void create(NewsDTO dto) {
        // 自动设置museumId（美术馆管理员/员工）
        if (!DataScopeContext.isSkipFilter()) {
            Long museumId = DataScopeContext.getMuseumId();
            if (museumId != null) {
                dto.setMuseumId(museumId);
            }
        }
        
        News news = new News();
        BeanUtil.copyProperties(dto, news);
        news.setViewCount(0);
        newsMapper.insert(news);
    }

    @Override
    public void update(NewsDTO dto) {
        News news = newsMapper.selectById(dto.getId());
        if (news == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        
        // 数据权限检查：美术馆管理员/员工只能修改本馆新闻
        if (!DataScopeContext.isSkipFilter()) {
            Long museumId = DataScopeContext.getMuseumId();
            if (museumId != null && !museumId.equals(news.getMuseumId())) {
                throw new BusinessException(ResultCode.NO_PERMISSION);
            }
        }
        
        BeanUtil.copyProperties(dto, news);
        newsMapper.updateById(news);
    }

    @Override
    public void delete(Long id) {
        News news = newsMapper.selectById(id);
        if (news == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        
        // 数据权限检查：美术馆管理员/员工只能删除本馆新闻
        if (!DataScopeContext.isSkipFilter()) {
            Long museumId = DataScopeContext.getMuseumId();
            if (museumId != null && !museumId.equals(news.getMuseumId())) {
                throw new BusinessException(ResultCode.NO_PERMISSION);
            }
        }
        
        newsMapper.deleteById(id);
    }

    @Override
    public void publish(Long id) {
        News news = newsMapper.selectById(id);
        if (news == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        news.setStatus(1);
        news.setPublishTime(LocalDateTime.now());
        newsMapper.updateById(news);
    }

    @Override
    public void unpublish(Long id) {
        News news = newsMapper.selectById(id);
        if (news == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        news.setStatus(2); // 已下架
        newsMapper.updateById(news);
    }

    @Override
    public void incrementViewCount(Long id) {
        newsMapper.incrementViewCount(id);
    }

    /**
     * 转换为VO
     */
    private NewsVO toVO(News news) {
        NewsVO vo = new NewsVO();
        BeanUtil.copyProperties(news, vo);
        
        // 填充关联信息
        if (news.getMuseumId() != null) {
            ArtMuseum museum = artMuseumMapper.selectById(news.getMuseumId());
            if (museum != null) {
                vo.setMuseumName(museum.getName());
            }
        }
        
        if (news.getExhibitionId() != null) {
            Exhibition exhibition = exhibitionMapper.selectById(news.getExhibitionId());
            if (exhibition != null) {
                vo.setExhibitionName(exhibition.getName());
            }
        }
        
        if (news.getArtworkId() != null) {
            Artwork artwork = artworkMapper.selectById(news.getArtworkId());
            if (artwork != null) {
                vo.setArtworkName(artwork.getName());
            }
        }
        
        return vo;
    }
}
