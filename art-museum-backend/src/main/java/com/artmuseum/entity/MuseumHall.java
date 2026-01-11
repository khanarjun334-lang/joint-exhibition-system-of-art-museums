package com.artmuseum.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 展厅实体
 */
@Data
@TableName("biz_museum_hall")
public class MuseumHall {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 美术馆ID */
    private Long museumId;

    /** 展厅名称 */
    private String name;

    /** 所在楼层 */
    private String floor;

    /** 面积(平方米) */
    private BigDecimal area;

    /** 容纳人数 */
    private Integer capacity;

    /** 展厅描述 */
    private String description;

    /** 状态 */
    private Integer status;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
