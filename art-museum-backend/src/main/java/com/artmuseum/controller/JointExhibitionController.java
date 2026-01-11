package com.artmuseum.controller;

import com.artmuseum.common.result.Result;
import com.artmuseum.dto.JointExhibitionDTO;
import com.artmuseum.service.JointExhibitionService;
import com.artmuseum.vo.JointExhibitionMemberVO;
import com.artmuseum.vo.JointExhibitionVO;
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
}
