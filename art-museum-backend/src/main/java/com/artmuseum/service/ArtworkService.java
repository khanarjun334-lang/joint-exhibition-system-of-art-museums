package com.artmuseum.service;

import com.artmuseum.dto.ArtworkDTO;
import com.artmuseum.vo.ArtworkVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.List;

/**
 * 艺术品服务接口
 */
public interface ArtworkService {

    /**
     * 分页查询艺术品
     */
    IPage<ArtworkVO> page(Integer pageNum, Integer pageSize, String name, Long museumId, Long categoryId);

    /**
     * 根据ID查询艺术品(增加浏览次数)
     */
    ArtworkVO getById(Long id);

    /**
     * 创建艺术品
     */
    void create(ArtworkDTO dto);

    /**
     * 更新艺术品
     */
    void update(ArtworkDTO dto);

    /**
     * 删除艺术品
     */
    void delete(Long id);

    /**
     * 搜索艺术品
     */
    IPage<ArtworkVO> search(Integer pageNum, Integer pageSize, String keyword);

    /**
     * 热度排行
     */
    List<ArtworkVO> ranking(Integer limit);
}
