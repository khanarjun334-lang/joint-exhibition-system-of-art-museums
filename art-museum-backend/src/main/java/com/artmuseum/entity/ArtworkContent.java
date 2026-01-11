package com.artmuseum.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 艺术品内容实体(CMS内容)
 */
@Data
@TableName("cms_artwork_content")
public class ArtworkContent implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 艺术品ID
     */
    private Long artworkId;

    /**
     * 使用的模板ID
     */
    private Long templateId;

    /**
     * 艺术家ID
     */
    private Long artistId;

    /**
     * 内容数据(JSON格式，根据模板Schema填写)
     */
    private String contentData;

    /**
     * 是否发布: 0-草稿, 1-已发布
     */
    private Integer published;

    /**
     * 发布时间
     */
    private LocalDateTime publishTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
