package com.artmuseum.service.impl;

import com.artmuseum.common.exception.BusinessException;
import com.artmuseum.dto.MuseumHallDTO;
import com.artmuseum.entity.Exhibition;
import com.artmuseum.entity.MuseumHall;
import com.artmuseum.mapper.ExhibitionMapper;
import com.artmuseum.mapper.MuseumHallMapper;
import com.artmuseum.service.MuseumHallService;
import com.artmuseum.vo.MuseumHallVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class MuseumHallServiceImpl implements MuseumHallService {

    @Autowired
    private MuseumHallMapper hallMapper;
    
    @Autowired
    private ExhibitionMapper exhibitionMapper;

    @Override
    public List<MuseumHallVO> getByMuseum(Long museumId) {
        List<MuseumHall> halls = hallMapper.selectList(
            new LambdaQueryWrapper<MuseumHall>()
                .eq(MuseumHall::getMuseumId, museumId)
                .orderByAsc(MuseumHall::getName)
        );
        return halls.stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    public void create(MuseumHallDTO dto) {
        MuseumHall hall = new MuseumHall();
        BeanUtils.copyProperties(dto, hall);
        hall.setStatus(1);
        hallMapper.insert(hall);
    }

    @Override
    public void update(MuseumHallDTO dto) {
        MuseumHall hall = hallMapper.selectById(dto.getId());
        if (hall == null) {
            throw new BusinessException("展厅不存在");
        }
        BeanUtils.copyProperties(dto, hall);
        hallMapper.updateById(hall);
    }

    @Override
    public void delete(Long id) {
        MuseumHall hall = hallMapper.selectById(id);
        if (hall == null) {
            throw new BusinessException("展厅不存在");
        }
        
        Long count = exhibitionMapper.selectCount(
            new LambdaQueryWrapper<Exhibition>()
                .eq(Exhibition::getHallId, id)
        );
        if (count > 0) {
            throw new BusinessException("展厅正在被展览使用，无法删除");
        }
        
        hallMapper.deleteById(id);
    }

    private MuseumHallVO toVO(MuseumHall hall) {
        MuseumHallVO vo = new MuseumHallVO();
        BeanUtils.copyProperties(hall, vo);
        return vo;
    }
}
