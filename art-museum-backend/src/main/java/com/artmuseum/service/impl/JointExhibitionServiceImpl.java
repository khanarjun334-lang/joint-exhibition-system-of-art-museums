package com.artmuseum.service.impl;

import com.artmuseum.common.exception.BusinessException;
import com.artmuseum.common.result.ResultCode;
import com.artmuseum.common.utils.DataScopeContext;
import com.artmuseum.common.utils.UserContext;
import com.artmuseum.dto.JointExhibitionDTO;
import com.artmuseum.entity.ArtMuseum;
import com.artmuseum.entity.JointExhibition;
import com.artmuseum.entity.JointExhibitionMember;
import com.artmuseum.mapper.ArtMuseumMapper;
import com.artmuseum.mapper.JointExhibitionMapper;
import com.artmuseum.mapper.JointExhibitionMemberMapper;
import com.artmuseum.service.JointExhibitionService;
import com.artmuseum.vo.JointExhibitionMemberVO;
import com.artmuseum.vo.JointExhibitionVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 联合展览服务实现类
 */
@Service
public class JointExhibitionServiceImpl implements JointExhibitionService {

    @Autowired
    private JointExhibitionMapper jointExhibitionMapper;

    @Autowired
    private JointExhibitionMemberMapper memberMapper;

    @Autowired
    private ArtMuseumMapper artMuseumMapper;

    @Override
    public IPage<JointExhibitionVO> page(Integer pageNum, Integer pageSize, String name, Long museumId) {
        Page<JointExhibition> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<JointExhibition> wrapper = new LambdaQueryWrapper<>();
        
        // 应用数据范围过滤：美术馆管理员只能看到自己发起的或参与的联展
        if (!DataScopeContext.isSkipFilter()) {
            Long scopeMuseumId = DataScopeContext.getMuseumId();
            if (scopeMuseumId != null) {
                // 查询该美术馆参与的所有联展ID
                // 注意：只显示发起方的联展，或者已确认参与的联展（状态为1）
                List<JointExhibitionMember> members = memberMapper.selectList(
                    new LambdaQueryWrapper<JointExhibitionMember>()
                        .eq(JointExhibitionMember::getMuseumId, scopeMuseumId)
                        .and(w -> w.eq(JointExhibitionMember::getRole, 1) // 发起方
                                  .or()
                                  .eq(JointExhibitionMember::getStatus, 1)) // 或已确认的参与方
                );
                List<Long> jointExhibitionIds = members.stream()
                    .map(JointExhibitionMember::getJointExhibitionId)
                    .collect(java.util.stream.Collectors.toList());
                
                if (!jointExhibitionIds.isEmpty()) {
                    wrapper.in(JointExhibition::getId, jointExhibitionIds);
                } else {
                    // 如果没有参与任何联展，返回空结果
                    wrapper.eq(JointExhibition::getId, -1L);
                }
            }
        }
        
        if (StringUtils.hasText(name)) {
            wrapper.like(JointExhibition::getName, name);
        }
        if (museumId != null) {
            wrapper.eq(JointExhibition::getInitiatorMuseumId, museumId);
        }
        wrapper.orderByDesc(JointExhibition::getCreateTime);
        IPage<JointExhibition> jointPage = jointExhibitionMapper.selectPage(page, wrapper);
        return jointPage.convert(this::toVO);
    }

    @Override
    public JointExhibitionVO getById(Long id) {
        JointExhibition joint = jointExhibitionMapper.selectById(id);
        if (joint == null) {
            throw new BusinessException(ResultCode.JOINT_EXHIBITION_NOT_FOUND);
        }
        JointExhibitionVO vo = toVO(joint);
        vo.setMembers(getMembers(id));
        return vo;
    }

    @Override
    @Transactional
    public void create(JointExhibitionDTO dto) {
        // 自动设置initiatorMuseumId（美术馆管理员/员工）
        if (!DataScopeContext.isSkipFilter()) {
            Long museumId = DataScopeContext.getMuseumId();
            if (museumId != null) {
                dto.setInitiatorMuseumId(museumId);
            }
        }
        
        JointExhibition joint = new JointExhibition();
        BeanUtils.copyProperties(dto, joint);
        joint.setStatus(0); // 筹备中
        jointExhibitionMapper.insert(joint);

        // 添加发起方为成员
        JointExhibitionMember member = new JointExhibitionMember();
        member.setJointExhibitionId(joint.getId());
        member.setMuseumId(dto.getInitiatorMuseumId());
        member.setRole(1); // 发起方
        member.setStatus(1); // 已确认
        memberMapper.insert(member);
    }

    @Override
    public void update(JointExhibitionDTO dto) {
        JointExhibition joint = jointExhibitionMapper.selectById(dto.getId());
        if (joint == null) {
            throw new BusinessException(ResultCode.JOINT_EXHIBITION_NOT_FOUND);
        }
        BeanUtils.copyProperties(dto, joint);
        jointExhibitionMapper.updateById(joint);
    }

    @Override
    public void invite(Long jointExhibitionId, Long museumId) {
        // 检查联展是否存在
        JointExhibition joint = jointExhibitionMapper.selectById(jointExhibitionId);
        if (joint == null) {
            throw new BusinessException(ResultCode.JOINT_EXHIBITION_NOT_FOUND);
        }
        // 检查美术馆是否存在
        ArtMuseum museum = artMuseumMapper.selectById(museumId);
        if (museum == null) {
            throw new BusinessException(ResultCode.MUSEUM_NOT_FOUND);
        }
        // 检查是否已是成员
        Long count = memberMapper.selectCount(
            new LambdaQueryWrapper<JointExhibitionMember>()
                .eq(JointExhibitionMember::getJointExhibitionId, jointExhibitionId)
                .eq(JointExhibitionMember::getMuseumId, museumId)
        );
        if (count > 0) {
            throw new BusinessException(ResultCode.ALREADY_MEMBER);
        }
        // 创建邀请
        JointExhibitionMember member = new JointExhibitionMember();
        member.setJointExhibitionId(jointExhibitionId);
        member.setMuseumId(museumId);
        member.setRole(2); // 参与方
        member.setStatus(0); // 待确认
        memberMapper.insert(member);
    }

    @Override
    public void confirm(Long jointExhibitionId, Long museumId) {
        // 获取当前用户的美术馆ID
        Long currentUserMuseumId = UserContext.getMuseumId();
        
        // 验证：只有受邀方自己才能确认
        if (currentUserMuseumId == null || !currentUserMuseumId.equals(museumId)) {
            throw new BusinessException("只有受邀方才能确认参与");
        }
        
        JointExhibitionMember member = getMember(jointExhibitionId, museumId);
        
        // 验证：只有待确认状态才能确认
        if (member.getStatus() != 0) {
            throw new BusinessException("该邀请已处理，无法重复确认");
        }
        
        // 验证：发起方不能确认自己
        if (member.getRole() == 1) {
            throw new BusinessException("发起方无需确认");
        }
        
        member.setStatus(1); // 已确认
        memberMapper.updateById(member);
    }

    @Override
    public void reject(Long jointExhibitionId, Long museumId) {
        // 获取当前用户的美术馆ID
        Long currentUserMuseumId = UserContext.getMuseumId();
        
        // 验证：只有受邀方自己才能拒绝
        if (currentUserMuseumId == null || !currentUserMuseumId.equals(museumId)) {
            throw new BusinessException("只有受邀方才能拒绝参与");
        }
        
        JointExhibitionMember member = getMember(jointExhibitionId, museumId);
        
        // 验证：只有待确认状态才能拒绝
        if (member.getStatus() != 0) {
            throw new BusinessException("该邀请已处理，无法重复拒绝");
        }
        
        // 验证：发起方不能拒绝自己
        if (member.getRole() == 1) {
            throw new BusinessException("发起方无需拒绝");
        }
        
        member.setStatus(2); // 已拒绝
        memberMapper.updateById(member);
    }

    @Override
    public List<JointExhibitionMemberVO> getMembers(Long jointExhibitionId) {
        List<JointExhibitionMember> members = memberMapper.selectList(
            new LambdaQueryWrapper<JointExhibitionMember>()
                .eq(JointExhibitionMember::getJointExhibitionId, jointExhibitionId)
                .orderByAsc(JointExhibitionMember::getRole)
        );
        return members.stream().map(this::toMemberVO).collect(Collectors.toList());
    }

    private JointExhibitionMember getMember(Long jointExhibitionId, Long museumId) {
        JointExhibitionMember member = memberMapper.selectOne(
            new LambdaQueryWrapper<JointExhibitionMember>()
                .eq(JointExhibitionMember::getJointExhibitionId, jointExhibitionId)
                .eq(JointExhibitionMember::getMuseumId, museumId)
        );
        if (member == null) {
            throw new BusinessException(ResultCode.JOINT_EXHIBITION_NOT_FOUND);
        }
        return member;
    }

    private JointExhibitionVO toVO(JointExhibition joint) {
        JointExhibitionVO vo = new JointExhibitionVO();
        BeanUtils.copyProperties(joint, vo);
        // 获取发起美术馆名称
        if (joint.getInitiatorMuseumId() != null) {
            ArtMuseum museum = artMuseumMapper.selectById(joint.getInitiatorMuseumId());
            if (museum != null) {
                vo.setInitiatorMuseumName(museum.getName());
            }
        }
        vo.setStatusText(getStatusText(joint.getStatus()));
        return vo;
    }

    private JointExhibitionMemberVO toMemberVO(JointExhibitionMember member) {
        JointExhibitionMemberVO vo = new JointExhibitionMemberVO();
        BeanUtils.copyProperties(member, vo);
        // 获取美术馆名称
        if (member.getMuseumId() != null) {
            ArtMuseum museum = artMuseumMapper.selectById(member.getMuseumId());
            if (museum != null) {
                vo.setMuseumName(museum.getName());
            }
        }
        vo.setRoleText(member.getRole() == 1 ? "发起方" : "参与方");
        vo.setStatusText(getMemberStatusText(member.getStatus()));
        return vo;
    }

    private String getStatusText(Integer status) {
        if (status == null) return "";
        switch (status) {
            case 0: return "筹备中";
            case 1: return "进行中";
            case 2: return "已结束";
            default: return "";
        }
    }

    private String getMemberStatusText(Integer status) {
        if (status == null) return "";
        switch (status) {
            case 0: return "待确认";
            case 1: return "已确认";
            case 2: return "已拒绝";
            default: return "";
        }
    }

    @Override
    public List<JointExhibitionVO> getPendingInvitations() {
        // 获取当前用户的美术馆ID
        Long currentMuseumId = DataScopeContext.getMuseumId();
        if (currentMuseumId == null) {
            return java.util.Collections.emptyList();
        }
        
        // 查询该美术馆待确认的邀请
        List<JointExhibitionMember> pendingMembers = memberMapper.selectList(
            new LambdaQueryWrapper<JointExhibitionMember>()
                .eq(JointExhibitionMember::getMuseumId, currentMuseumId)
                .eq(JointExhibitionMember::getRole, 2) // 参与方
                .eq(JointExhibitionMember::getStatus, 0) // 待确认
        );
        
        if (pendingMembers.isEmpty()) {
            return java.util.Collections.emptyList();
        }
        
        // 获取对应的联展信息
        List<Long> jointExhibitionIds = pendingMembers.stream()
            .map(JointExhibitionMember::getJointExhibitionId)
            .collect(Collectors.toList());
        
        List<JointExhibition> jointExhibitions = jointExhibitionMapper.selectBatchIds(jointExhibitionIds);
        
        return jointExhibitions.stream()
            .map(this::toVO)
            .collect(Collectors.toList());
    }
}
