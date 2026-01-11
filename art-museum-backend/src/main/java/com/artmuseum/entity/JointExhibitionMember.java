package com.artmuseum.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 联合展览成员实体
 */
@Data
@TableName("biz_joint_exhibition_member")
public class JointExhibitionMember implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 联展ID
     */
    private Long jointExhibitionId;

    /**
     * 美术馆ID
     */
    private Long museumId;

    /**
     * 角色: 1-发起方, 2-参与方
     */
    private Integer role;

    /**
     * 状态: 0-待确认, 1-已确认, 2-已拒绝
     */
    private Integer status;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
