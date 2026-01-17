package com.artmuseum.service;

import com.artmuseum.dto.BannerDTO;
import com.artmuseum.vo.BannerVO;
import com.baomidou.mybatisplus.core.metadata.IPage;

import java.util.List;

/**
 * 轮播图服务接口
 */
public interface BannerService {

    /**
     * 分页查询轮播图
     */
    IPage<BannerVO> page(Integer pageNum, Integer pageSize, String position, Integer status);

    /**
     * 获取有效的轮播图列表（用于前台展示）
     */
    List<BannerVO> getActiveBanners(String position);

    /**
     * 根据ID查询
     */
    BannerVO getById(Long id);

    /**
     * 创建轮播图
     */
    void create(BannerDTO dto);

    /**
     * 更新轮播图
     */
    void update(BannerDTO dto);

    /**
     * 删除轮播图
     */
    void delete(Long id);

    /**
     * 记录点击
     */
    void recordClick(Long id);
}
