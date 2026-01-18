package com.artmuseum.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.artmuseum.common.exception.BusinessException;
import com.artmuseum.common.result.ResultCode;
import com.artmuseum.common.utils.DataScopeContext;
import com.artmuseum.dto.BannerDTO;
import com.artmuseum.entity.Banner;
import com.artmuseum.mapper.BannerMapper;
import com.artmuseum.service.BannerService;
import com.artmuseum.vo.BannerVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 轮播图服务实现类
 */
@Service
public class BannerServiceImpl implements BannerService {

    @Autowired
    private BannerMapper bannerMapper;

    @Override
    public IPage<BannerVO> page(Integer pageNum, Integer pageSize, String position, Integer status) {
        Page<Banner> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Banner> wrapper = new LambdaQueryWrapper<>();
        
        // Banner实体没有museumId字段，不应用数据范围过滤
        
        if (position != null && !position.isEmpty()) {
            wrapper.eq(Banner::getPosition, position);
        }
        if (status != null) {
            wrapper.eq(Banner::getStatus, status);
        }
        
        wrapper.orderByDesc(Banner::getSortOrder)
                .orderByDesc(Banner::getCreateTime);
        
        IPage<Banner> bannerPage = bannerMapper.selectPage(page, wrapper);
        return bannerPage.convert(this::toVO);
    }

    @Override
    public List<BannerVO> getActiveBanners(String position) {
        LambdaQueryWrapper<Banner> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Banner::getStatus, 1) // 启用状态
                .eq(Banner::getPosition, position);
        
        LocalDateTime now = LocalDateTime.now();
        wrapper.and(w -> w.isNull(Banner::getStartTime)
                .or().le(Banner::getStartTime, now));
        wrapper.and(w -> w.isNull(Banner::getEndTime)
                .or().ge(Banner::getEndTime, now));
        
        wrapper.orderByDesc(Banner::getSortOrder);
        
        return bannerMapper.selectList(wrapper).stream()
                .map(this::toVO)
                .collect(Collectors.toList());
    }

    @Override
    public BannerVO getById(Long id) {
        Banner banner = bannerMapper.selectById(id);
        if (banner == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        return toVO(banner);
    }

    @Override
    public void create(BannerDTO dto) {
        // Banner实体没有museumId字段，不设置museumId
        
        Banner banner = new Banner();
        BeanUtil.copyProperties(dto, banner);
        banner.setViewCount(0);
        banner.setClickCount(0);
        bannerMapper.insert(banner);
    }

    @Override
    public void update(BannerDTO dto) {
        Banner banner = bannerMapper.selectById(dto.getId());
        if (banner == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        
        // Banner实体没有museumId字段，不进行数据权限检查
        
        BeanUtil.copyProperties(dto, banner);
        bannerMapper.updateById(banner);
    }

    @Override
    public void delete(Long id) {
        Banner banner = bannerMapper.selectById(id);
        if (banner == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        
        // Banner实体没有museumId字段，不进行数据权限检查
        
        bannerMapper.deleteById(id);
    }

    @Override
    public void recordClick(Long id) {
        bannerMapper.incrementClickCount(id);
    }

    /**
     * 转换为VO
     */
    private BannerVO toVO(Banner banner) {
        BannerVO vo = new BannerVO();
        BeanUtil.copyProperties(banner, vo);
        return vo;
    }
}
