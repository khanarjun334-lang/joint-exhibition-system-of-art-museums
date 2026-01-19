package com.artmuseum.service;

import com.artmuseum.dto.JointExhibitionDTO;
import com.artmuseum.vo.JointExhibitionMemberVO;
import com.artmuseum.vo.JointExhibitionVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.List;

/**
 * 联合展览服务接口
 */
public interface JointExhibitionService {

    /**
     * 分页查询联合展览
     */
    IPage<JointExhibitionVO> page(Integer pageNum, Integer pageSize, String name, Long museumId);

    /**
     * 根据ID查询联合展览详情
     */
    JointExhibitionVO getById(Long id);

    /**
     * 创建联合展览
     */
    void create(JointExhibitionDTO dto);

    /**
     * 更新联合展览
     */
    void update(JointExhibitionDTO dto);

    /**
     * 邀请美术馆参与
     */
    void invite(Long jointExhibitionId, Long museumId);

    /**
     * 确认参与
     */
    void confirm(Long jointExhibitionId, Long museumId);

    /**
     * 拒绝参与
     */
    void reject(Long jointExhibitionId, Long museumId);

    /**
     * 获取成员列表
     */
    List<JointExhibitionMemberVO> getMembers(Long jointExhibitionId);

    /**
     * 获取待确认的邀请列表（当前用户作为受邀方）
     */
    List<JointExhibitionVO> getPendingInvitations();
}
