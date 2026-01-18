package com.artmuseum.mapper;

import com.artmuseum.entity.Exhibition;
import com.artmuseum.vo.StatusDistribution;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 展览Mapper
 */
@Mapper
public interface ExhibitionMapper extends BaseMapper<Exhibition> {

    /**
     * 统计指定美术馆的展览数量
     */
    Long countByMuseum(@Param("museumId") Long museumId);

    /**
     * 统计指定美术馆进行中的展览数量
     */
    Long countOngoingByMuseum(@Param("museumId") Long museumId);

    /**
     * 获取指定美术馆的展览状态分布
     */
    List<StatusDistribution> getStatusDistributionByMuseum(@Param("museumId") Long museumId);
}
