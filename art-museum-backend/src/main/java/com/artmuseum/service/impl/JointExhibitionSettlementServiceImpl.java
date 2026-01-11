package com.artmuseum.service.impl;

import com.artmuseum.entity.*;
import com.artmuseum.mapper.*;
import com.artmuseum.service.JointExhibitionSettlementService;
import com.artmuseum.vo.JointExhibitionSettlementVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class JointExhibitionSettlementServiceImpl implements JointExhibitionSettlementService {

    @Autowired
    private JointExhibitionSettlementMapper settlementMapper;
    
    @Autowired
    private JointExhibitionMemberMapper memberMapper;
    
    @Autowired
    private ArtMuseumMapper artMuseumMapper;
    
    @Autowired
    private JointExhibitionMapper jointExhibitionMapper;

    @Override
    public List<JointExhibitionSettlementVO> getSettlement(Long jointExhibitionId) {
        List<JointExhibitionSettlement> list = settlementMapper.selectList(
            new LambdaQueryWrapper<JointExhibitionSettlement>()
                .eq(JointExhibitionSettlement::getJointExhibitionId, jointExhibitionId)
        );
        
        if (list.isEmpty()) {
            List<JointExhibitionMember> members = memberMapper.selectList(
                new LambdaQueryWrapper<JointExhibitionMember>()
                    .eq(JointExhibitionMember::getJointExhibitionId, jointExhibitionId)
                    .eq(JointExhibitionMember::getStatus, 1)
            );
            return members.stream().map(m -> {
                JointExhibitionSettlementVO vo = new JointExhibitionSettlementVO();
                vo.setJointExhibitionId(jointExhibitionId);
                vo.setMuseumId(m.getMuseumId());
                ArtMuseum museum = artMuseumMapper.selectById(m.getMuseumId());
                if (museum != null) vo.setMuseumName(museum.getName());
                vo.setTotalIncome(BigDecimal.ZERO);
                vo.setTotalExpense(BigDecimal.ZERO);
                vo.setSettlementAmount(BigDecimal.ZERO);
                vo.setStatus(0);
                vo.setStatusText("待结算");
                return vo;
            }).collect(Collectors.toList());
        }
        
        return list.stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void executeSettlement(Long jointExhibitionId) {
        List<JointExhibitionMember> members = memberMapper.selectList(
            new LambdaQueryWrapper<JointExhibitionMember>()
                .eq(JointExhibitionMember::getJointExhibitionId, jointExhibitionId)
                .eq(JointExhibitionMember::getStatus, 1)
        );
        
        settlementMapper.delete(
            new LambdaQueryWrapper<JointExhibitionSettlement>()
                .eq(JointExhibitionSettlement::getJointExhibitionId, jointExhibitionId)
        );
        
        for (JointExhibitionMember member : members) {
            JointExhibitionSettlement settlement = new JointExhibitionSettlement();
            settlement.setJointExhibitionId(jointExhibitionId);
            settlement.setMuseumId(member.getMuseumId());
            settlement.setTotalIncome(BigDecimal.ZERO);
            settlement.setTotalExpense(BigDecimal.ZERO);
            settlement.setSettlementAmount(BigDecimal.ZERO);
            settlement.setStatus(1);
            settlement.setSettlementTime(LocalDateTime.now());
            settlementMapper.insert(settlement);
        }
        
        JointExhibition je = jointExhibitionMapper.selectById(jointExhibitionId);
        if (je != null) {
            je.setStatus(7);
            jointExhibitionMapper.updateById(je);
        }
    }

    private JointExhibitionSettlementVO toVO(JointExhibitionSettlement settlement) {
        JointExhibitionSettlementVO vo = new JointExhibitionSettlementVO();
        BeanUtils.copyProperties(settlement, vo);
        
        ArtMuseum museum = artMuseumMapper.selectById(settlement.getMuseumId());
        if (museum != null) vo.setMuseumName(museum.getName());
        
        vo.setStatusText(settlement.getStatus() == 1 ? "已结算" : "待结算");
        return vo;
    }
}
