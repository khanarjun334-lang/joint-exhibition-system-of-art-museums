package com.artmuseum.controller;

import com.artmuseum.common.result.Result;
import com.artmuseum.dto.JointExhibitionDTO;
import com.artmuseum.dto.JointExhibitionArtworkDTO;
import com.artmuseum.service.JointExhibitionService;
import com.artmuseum.service.JointExhibitionArtworkService;
import com.artmuseum.service.JointExhibitionSettlementService;
import com.artmuseum.vo.JointExhibitionMemberVO;
import com.artmuseum.vo.JointExhibitionVO;
import com.artmuseum.vo.JointExhibitionArtworkVO;
import com.artmuseum.vo.JointExhibitionSettlementVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 联合展览管理控制器
 */
@RestController
@RequestMapping("/api/joint-exhibitions")
public class JointExhibitionController {

    @Autowired
    private JointExhibitionService jointExhibitionService;
    
    @Autowired
    private JointExhibitionArtworkService jointArtworkService;
    
    @Autowired
    private JointExhibitionSettlementService settlementService;

    /**
     * 分页查询联合展览列表
     */
    @GetMapping
    public Result<IPage<JointExhibitionVO>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long museumId) {
        IPage<JointExhibitionVO> page = jointExhibitionService.page(pageNum, pageSize, name, museumId);
        return Result.success(page);
    }

    /**
     * 根据ID查询联合展览详情
     */
    @GetMapping("/{id}")
    public Result<JointExhibitionVO> getById(@PathVariable Long id) {
        JointExhibitionVO vo = jointExhibitionService.getById(id);
        return Result.success(vo);
    }

    /**
     * 创建联合展览
     */
    @PostMapping
    public Result<Void> create(@RequestBody @Validated JointExhibitionDTO dto) {
        jointExhibitionService.create(dto);
        return Result.success();
    }

    /**
     * 更新联合展览
     */
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody @Validated JointExhibitionDTO dto) {
        dto.setId(id);
        jointExhibitionService.update(dto);
        return Result.success();
    }

    /**
     * 邀请美术馆参与
     */
    @PostMapping("/{id}/invite")
    public Result<Void> invite(@PathVariable Long id, @RequestParam Long museumId) {
        jointExhibitionService.invite(id, museumId);
        return Result.success();
    }

    /**
     * 确认参与
     */
    @PutMapping("/{id}/confirm")
    public Result<Void> confirm(@PathVariable Long id, @RequestParam Long museumId) {
        jointExhibitionService.confirm(id, museumId);
        return Result.success();
    }

    /**
     * 拒绝参与
     */
    @PutMapping("/{id}/reject")
    public Result<Void> reject(@PathVariable Long id, @RequestParam Long museumId) {
        jointExhibitionService.reject(id, museumId);
        return Result.success();
    }

    /**
     * 获取成员列表
     */
    @GetMapping("/{id}/members")
    public Result<List<JointExhibitionMemberVO>> getMembers(@PathVariable Long id) {
        List<JointExhibitionMemberVO> members = jointExhibitionService.getMembers(id);
        return Result.success(members);
    }

    /**
     * 获取待确认的邀请列表（当前用户作为受邀方）
     */
    @GetMapping("/pending-invitations")
    public Result<List<JointExhibitionVO>> getPendingInvitations() {
        List<JointExhibitionVO> invitations = jointExhibitionService.getPendingInvitations();
        return Result.success(invitations);
    }

    /**
     * 提交参展艺术品
     */
    @PostMapping("/{id}/artworks")
    public Result<Void> submitArtwork(@PathVariable Long id, @RequestBody JointExhibitionArtworkDTO dto) {
        jointArtworkService.submitArtwork(id, dto);
        return Result.success();
    }

    /**
     * 获取参展艺术品列表
     */
    @GetMapping("/{id}/artworks")
    public Result<List<JointExhibitionArtworkVO>> getArtworks(@PathVariable Long id) {
        List<JointExhibitionArtworkVO> list = jointArtworkService.getArtworks(id);
        return Result.success(list);
    }

    /**
     * 审核参展艺术品
     */
    @PutMapping("/{id}/artworks/{artworkId}/audit")
    public Result<Void> auditArtwork(@PathVariable Long id, @PathVariable Long artworkId, @RequestParam Boolean approved) {
        jointArtworkService.auditArtwork(id, artworkId, approved);
        return Result.success();
    }

    /**
     * 获取结算信息
     */
    @GetMapping("/{id}/settlement")
    public Result<List<JointExhibitionSettlementVO>> getSettlement(@PathVariable Long id) {
        List<JointExhibitionSettlementVO> list = settlementService.getSettlement(id);
        return Result.success(list);
    }

    /**
     * 执行结算
     */
    @PostMapping("/{id}/settlement")
    public Result<Void> executeSettlement(@PathVariable Long id) {
        settlementService.executeSettlement(id);
        return Result.success();
    }
}
