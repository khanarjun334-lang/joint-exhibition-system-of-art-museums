package com.artmuseum.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 展览艺术品关联实体
 */
@Data
@TableName("biz_exhibition_artwork")
public class ExhibitionArtwork implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 展览ID
     */
    private Long exhibitionId;

    /**
     * 艺术品ID
     */
    private Long artworkId;

    /**
     * 排序
     */
    private Integer sort;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
