package com.artmuseum.service;

import com.artmuseum.dto.ArtMuseumDTO;
import com.artmuseum.vo.ArtMuseumVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.List;

/**
 * 美术馆服务接口
 */
public interface ArtMuseumService {

    /**
     * 分页查询美术馆
     */
    IPage<ArtMuseumVO> page(Integer pageNum, Integer pageSize, String name);

    /**
     * 查询所有美术馆(下拉选择用)
     */
    List<ArtMuseumVO> listAll();

    /**
     * 根据ID查询美术馆
     */
    ArtMuseumVO getById(Long id);

    /**
     * 创建美术馆
     */
    void create(ArtMuseumDTO dto);

    /**
     * 更新美术馆
     */
    void update(ArtMuseumDTO dto);

    /**
     * 删除美术馆
     */
    void delete(Long id);
}
