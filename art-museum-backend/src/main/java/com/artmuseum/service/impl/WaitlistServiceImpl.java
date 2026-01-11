package com.artmuseum.service.impl;

import com.artmuseum.common.exception.BusinessException;
import com.artmuseum.dto.WaitlistDTO;
import com.artmuseum.entity.*;
import com.artmuseum.mapper.*;
import com.artmuseum.service.WaitlistService;
import com.artmuseum.vo.WaitlistVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class WaitlistServiceImpl implements WaitlistService {

    @Autowired
    private ReservationWaitlistMapper waitlistMapper;
    
    @Autowired
    private ExhibitionMapper exhibitionMapper;
    
    @Autowired
    private UserMapper userMapper;

    @Override
    @Transactional
    public void joinWaitlist(WaitlistDTO dto, Long userId) {
        Long count = waitlistMapper.selectCount(
            new LambdaQueryWrapper<ReservationWaitlist>()
                .eq(ReservationWaitlist::getUserId, userId)
                .eq(ReservationWaitlist::getTimeSlotId, dto.getTimeSlotId())
                .eq(ReservationWaitlist::getStatus, 1)
        );
        if (count > 0) {
            throw new BusinessException("您已在该时段的候补队列中");
        }
        
        Integer maxQueueNumber = waitlistMapper.selectList(
            new LambdaQueryWrapper<ReservationWaitlist>()
                .eq(ReservationWaitlist::getTimeSlotId, dto.getTimeSlotId())
                .eq(ReservationWaitlist::getStatus, 1)
                .orderByDesc(ReservationWaitlist::getQueueNumber)
                .last("LIMIT 1")
        ).stream().findFirst().map(ReservationWaitlist::getQueueNumber).orElse(0);
        
        ReservationWaitlist waitlist = new ReservationWaitlist();
        waitlist.setUserId(userId);
        waitlist.setExhibitionId(dto.getExhibitionId());
        waitlist.setTimeSlotId(dto.getTimeSlotId());
        waitlist.setQueueNumber(maxQueueNumber + 1);
        waitlist.setStatus(1);
        waitlistMapper.insert(waitlist);
    }

    @Override
    public void cancelWaitlist(Long id, Long userId) {
        ReservationWaitlist waitlist = waitlistMapper.selectById(id);
        if (waitlist == null) {
            throw new BusinessException("候补记录不存在");
        }
        if (!waitlist.getUserId().equals(userId)) {
            throw new BusinessException("无权操作");
        }
        waitlist.setStatus(0);
        waitlistMapper.updateById(waitlist);
    }

    @Override
    public List<WaitlistVO> getMyWaitlist(Long userId) {
        List<ReservationWaitlist> list = waitlistMapper.selectList(
            new LambdaQueryWrapper<ReservationWaitlist>()
                .eq(ReservationWaitlist::getUserId, userId)
                .orderByDesc(ReservationWaitlist::getCreateTime)
        );
        return list.stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void promoteFromWaitlist(Long timeSlotId) {
        ReservationWaitlist first = waitlistMapper.selectOne(
            new LambdaQueryWrapper<ReservationWaitlist>()
                .eq(ReservationWaitlist::getTimeSlotId, timeSlotId)
                .eq(ReservationWaitlist::getStatus, 1)
                .orderByAsc(ReservationWaitlist::getQueueNumber)
                .last("LIMIT 1")
        );
        if (first != null) {
            first.setStatus(2);
            waitlistMapper.updateById(first);
        }
    }

    private WaitlistVO toVO(ReservationWaitlist waitlist) {
        WaitlistVO vo = new WaitlistVO();
        BeanUtils.copyProperties(waitlist, vo);
        
        Exhibition exhibition = exhibitionMapper.selectById(waitlist.getExhibitionId());
        if (exhibition != null) vo.setExhibitionName(exhibition.getName());
        
        User user = userMapper.selectById(waitlist.getUserId());
        if (user != null) vo.setUserName(user.getNickname());
        
        switch (waitlist.getStatus()) {
            case 0: vo.setStatusText("已取消"); break;
            case 1: vo.setStatusText("排队中"); break;
            case 2: vo.setStatusText("已转正"); break;
            case 3: vo.setStatusText("已过期"); break;
        }
        return vo;
    }
}
