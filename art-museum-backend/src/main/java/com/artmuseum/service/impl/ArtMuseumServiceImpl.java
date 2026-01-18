package com.artmuseum.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.artmuseum.common.exception.BusinessException;
import com.artmuseum.common.result.ResultCode;
import com.artmuseum.common.utils.DataScopeContext;
import com.artmuseum.dto.ArtMuseumDTO;
import com.artmuseum.entity.ArtMuseum;
import com.artmuseum.mapper.ArtMuseumMapper;
import com.artmuseum.service.ArtMuseumService;
import com.artmuseum.vo.ArtMuseumVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 美术馆服务实现
 */
@Service
public class ArtMuseumServiceImpl implements ArtMuseumService {

    @Autowired
    private ArtMuseumMapper artMuseumMapper;

    @Override
    public IPage<ArtMuseumVO> page(Integer pageNum, Integer pageSize, String name) {
        Page<ArtMuseum> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ArtMuseum> wrapper = new LambdaQueryWrapper<>();
        
        if (name != null && !name.isEmpty()) {
            wrapper.like(ArtMuseum::getName, name);
        }
        wrapper.orderByDesc(ArtMuseum::getCreateTime);

        IPage<ArtMuseum> museumPage = artMuseumMapper.selectPage(page, wrapper);
        
        return museumPage.convert(this::toVO);
    }

    @Override
    public List<ArtMuseumVO> listAll() {
        List<ArtMuseum> list = artMuseumMapper.selectList(
                new LambdaQueryWrapper<ArtMuseum>()
                        .eq(ArtMuseum::getStatus, 1)
                        .orderByAsc(ArtMuseum::getName)
        );
        return list.stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    public ArtMuseumVO getById(Long id) {
        ArtMuseum museum = artMuseumMapper.selectById(id);
        if (museum == null) {
            throw new BusinessException(ResultCode.MUSEUM_NOT_FOUND);
        }
        return toVO(museum);
    }

    @Override
    @Transactional
    public void create(ArtMuseumDTO dto) {
        // 检查名称是否存在
        Long count = artMuseumMapper.selectCount(
                new LambdaQueryWrapper<ArtMuseum>()
                        .eq(ArtMuseum::getName, dto.getName())
        );
        if (count > 0) {
            throw new BusinessException(ResultCode.MUSEUM_NAME_EXISTS);
        }

        ArtMuseum museum = new ArtMuseum();
        BeanUtil.copyProperties(dto, museum);
        museum.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        museum.setCreateTime(LocalDateTime.now());
        museum.setDeleted(0);

        artMuseumMapper.insert(museum);
    }

    @Override
    @Transactional
    public void update(ArtMuseumDTO dto) {
        ArtMuseum museum = artMuseumMapper.selectById(dto.getId());
        if (museum == null) {
            throw new BusinessException(ResultCode.MUSEUM_NOT_FOUND);
        }

        // 数据权限检查：美术馆管理员只能修改自己的美术馆
        if (!DataScopeContext.isSkipFilter()) {
            Long museumId = DataScopeContext.getMuseumId();
            if (museumId != null && !museumId.equals(dto.getId())) {
                throw new BusinessException(ResultCode.NO_PERMISSION);
            }
        }

        // 检查名称是否被其他美术馆使用
        if (!museum.getName().equals(dto.getName())) {
            Long count = artMuseumMapper.selectCount(
                    new LambdaQueryWrapper<ArtMuseum>()
                            .eq(ArtMuseum::getName, dto.getName())
                            .ne(ArtMuseum::getId, dto.getId())
            );
            if (count > 0) {
                throw new BusinessException(ResultCode.MUSEUM_NAME_EXISTS);
            }
        }

        BeanUtil.copyProperties(dto, museum, "createTime", "deleted");
        museum.setUpdateTime(LocalDateTime.now());

        artMuseumMapper.updateById(museum);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        ArtMuseum museum = artMuseumMapper.selectById(id);
        if (museum == null) {
            throw new BusinessException(ResultCode.MUSEUM_NOT_FOUND);
        }
        artMuseumMapper.deleteById(id);
    }

    private ArtMuseumVO toVO(ArtMuseum museum) {
        ArtMuseumVO vo = new ArtMuseumVO();
        BeanUtil.copyProperties(museum, vo);
        
        // 解析设施信息 JSON
        if (museum.getFacilities() != null && !museum.getFacilities().isEmpty()) {
            try {
                vo.setFacilitiesList(JSONUtil.toList(museum.getFacilities(), String.class));
            } catch (Exception e) {
                vo.setFacilitiesList(new ArrayList<>());
            }
        }
        
        // 解析图片列表 JSON
        if (museum.getImages() != null && !museum.getImages().isEmpty()) {
            try {
                vo.setImagesList(JSONUtil.toList(museum.getImages(), String.class));
            } catch (Exception e) {
                vo.setImagesList(new ArrayList<>());
            }
        }
        
        return vo;
    }
}
