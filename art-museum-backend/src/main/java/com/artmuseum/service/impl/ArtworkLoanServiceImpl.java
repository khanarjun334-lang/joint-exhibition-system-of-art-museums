package com.artmuseum.service.impl;

import com.artmuseum.common.exception.BusinessException;
import com.artmuseum.dto.ArtworkLoanDTO;
import com.artmuseum.entity.*;
import com.artmuseum.mapper.*;
import com.artmuseum.service.ArtworkLoanService;
import com.artmuseum.vo.ArtworkLoanVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ArtworkLoanServiceImpl implements ArtworkLoanService {

    @Autowired
    private ArtworkLoanMapper artworkLoanMapper;
    
    @Autowired
    private ArtworkMapper artworkMapper;
    
    @Autowired
    private ArtMuseumMapper artMuseumMapper;
    
    @Autowired
    private ExhibitionMapper exhibitionMapper;

    @Override
    @Transactional
    public void loan(Long artworkId, ArtworkLoanDTO dto) {
        Artwork artwork = artworkMapper.selectById(artworkId);
        if (artwork == null) {
            throw new BusinessException("艺术品不存在");
        }
        if (artwork.getStatus() == 2) {
            throw new BusinessException("艺术品已借出，无法重复借出");
        }
        
        ArtworkLoan loan = new ArtworkLoan();
        loan.setArtworkId(artworkId);
        loan.setFromMuseumId(artwork.getMuseumId());
        loan.setToMuseumId(dto.getToMuseumId());
        loan.setExhibitionId(dto.getExhibitionId());
        loan.setLoanDate(LocalDate.now());
        loan.setExpectedReturnDate(dto.getExpectedReturnDate());
        loan.setRemark(dto.getRemark());
        loan.setStatus(1);
        artworkLoanMapper.insert(loan);
        
        artwork.setStatus(2);
        artworkMapper.updateById(artwork);
    }

    @Override
    @Transactional
    public void returnArtwork(Long artworkId) {
        Artwork artwork = artworkMapper.selectById(artworkId);
        if (artwork == null) {
            throw new BusinessException("艺术品不存在");
        }
        if (artwork.getStatus() != 2) {
            throw new BusinessException("艺术品未借出，无法归还");
        }
        
        ArtworkLoan loan = artworkLoanMapper.selectOne(
            new LambdaQueryWrapper<ArtworkLoan>()
                .eq(ArtworkLoan::getArtworkId, artworkId)
                .eq(ArtworkLoan::getStatus, 1)
                .orderByDesc(ArtworkLoan::getCreateTime)
                .last("LIMIT 1")
        );
        if (loan != null) {
            loan.setReturnDate(LocalDate.now());
            loan.setStatus(2);
            artworkLoanMapper.updateById(loan);
        }
        
        artwork.setStatus(1);
        artworkMapper.updateById(artwork);
    }

    @Override
    public List<ArtworkLoanVO> getLoanHistory(Long artworkId) {
        List<ArtworkLoan> loans = artworkLoanMapper.selectList(
            new LambdaQueryWrapper<ArtworkLoan>()
                .eq(ArtworkLoan::getArtworkId, artworkId)
                .orderByDesc(ArtworkLoan::getCreateTime)
        );
        return loans.stream().map(this::toVO).collect(Collectors.toList());
    }
    
    private ArtworkLoanVO toVO(ArtworkLoan loan) {
        ArtworkLoanVO vo = new ArtworkLoanVO();
        BeanUtils.copyProperties(loan, vo);
        
        Artwork artwork = artworkMapper.selectById(loan.getArtworkId());
        if (artwork != null) vo.setArtworkName(artwork.getName());
        
        ArtMuseum fromMuseum = artMuseumMapper.selectById(loan.getFromMuseumId());
        if (fromMuseum != null) vo.setFromMuseumName(fromMuseum.getName());
        
        ArtMuseum toMuseum = artMuseumMapper.selectById(loan.getToMuseumId());
        if (toMuseum != null) vo.setToMuseumName(toMuseum.getName());
        
        if (loan.getExhibitionId() != null) {
            Exhibition exhibition = exhibitionMapper.selectById(loan.getExhibitionId());
            if (exhibition != null) vo.setExhibitionName(exhibition.getName());
        }
        
        vo.setStatusText(loan.getStatus() == 1 ? "借出中" : "已归还");
        return vo;
    }
}
