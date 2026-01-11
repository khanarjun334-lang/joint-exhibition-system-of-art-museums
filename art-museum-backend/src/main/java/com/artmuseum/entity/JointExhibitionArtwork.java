package com.artmuseum.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 联合展览艺术品实体
 */
@Data
@TableName("biz_joint_exhibition_artwork")
public class JointExhibitionArtwork {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 联合展览ID */
    private Long jointExhibitionId;

    /** 艺术品ID */
    private Long artworkId;

    /** 提供美术馆ID */
    private Long museumId;

    /** 状态(0待审核1已通过2已拒绝) */
    private Integer status;

    /** 提交时间 */
    private LocalDateTime submitTime;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
