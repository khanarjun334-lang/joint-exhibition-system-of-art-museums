package com.artmuseum.service.impl;

import com.artmuseum.common.exception.BusinessException;
import com.artmuseum.dto.JointExhibitionArtworkDTO;
import com.artmuseum.entity.*;
import com.artmuseum.mapper.*;
import com.artmuseum.service.JointExhibitionArtworkService;
import com.artmuseum.vo.JointExhibitionArtworkVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class JointExhibitionArtworkServiceImpl implements JointExhibitionArtworkService {

    @Autowired
    private JointExhibitionArtworkMapper jointArtworkMapper;
    
    @Autowired
    private ArtworkMapper artworkMapper;
    
    @Autowired
    private ArtMuseumMapper artMuseumMapper;

    @Override
    public void submitArtwork(Long jointExhibitionId, JointExhibitionArtworkDTO dto) {
        Long count = jointArtworkMapper.selectCount(
            new LambdaQueryWrapper<JointExhibitionArtwork>()
                .eq(JointExhibitionArtwork::getJointExhibitionId, jointExhibitionId)
                .eq(JointExhibitionArtwork::getArtworkId, dto.getArtworkId())
        );
        if (count > 0) {
            throw new BusinessException("该艺术品已提交");
        }
        
        JointExhibitionArtwork artwork = new JointExhibitionArtwork();
        artwork.setJointExhibitionId(jointExhibitionId);
        artwork.setArtworkId(dto.getArtworkId());
        artwork.setMuseumId(dto.getMuseumId());
        artwork.setStatus(0);
        artwork.setSubmitTime(LocalDateTime.now());
        jointArtworkMapper.insert(artwork);
    }

    @Override
    public List<JointExhibitionArtworkVO> getArtworks(Long jointExhibitionId) {
        List<JointExhibitionArtwork> list = jointArtworkMapper.selectList(
            new LambdaQueryWrapper<JointExhibitionArtwork>()
                .eq(JointExhibitionArtwork::getJointExhibitionId, jointExhibitionId)
                .orderByDesc(JointExhibitionArtwork::getCreateTime)
        );
        return list.stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    public void auditArtwork(Long jointExhibitionId, Long artworkId, Boolean approved) {
        JointExhibitionArtwork artwork = jointArtworkMapper.selectOne(
            new LambdaQueryWrapper<JointExhibitionArtwork>()
                .eq(JointExhibitionArtwork::getJointExhibitionId, jointExhibitionId)
                .eq(JointExhibitionArtwork::getArtworkId, artworkId)
        );
        if (artwork == null) {
            throw new BusinessException("艺术品不存在");
        }
        artwork.setStatus(approved ? 1 : 2);
        jointArtworkMapper.updateById(artwork);
    }

    private JointExhibitionArtworkVO toVO(JointExhibitionArtwork ja) {
        JointExhibitionArtworkVO vo = new JointExhibitionArtworkVO();
        BeanUtils.copyProperties(ja, vo);
        
        Artwork artwork = artworkMapper.selectById(ja.getArtworkId());
        if (artwork != null) {
            vo.setArtworkName(artwork.getName());
            vo.setArtworkCover(artwork.getCoverImage());
        }
        
        ArtMuseum museum = artMuseumMapper.selectById(ja.getMuseumId());
        if (museum != null) vo.setMuseumName(museum.getName());
        
        switch (ja.getStatus()) {
            case 0: vo.setStatusText("待审核"); break;
            case 1: vo.setStatusText("已通过"); break;
            case 2: vo.setStatusText("已拒绝"); break;
        }
        return vo;
    }
}
