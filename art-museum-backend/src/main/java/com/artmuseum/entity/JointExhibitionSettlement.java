package com.artmuseum.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 联合展览结算实体
 */
@Data
@TableName("biz_joint_exhibition_settlement")
public class JointExhibitionSettlement {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 联合展览ID */
    private Long jointExhibitionId;

    /** 美术馆ID */
    private Long museumId;

    /** 总收入 */
    private BigDecimal totalIncome;

    /** 总支出 */
    private BigDecimal totalExpense;

    /** 结算金额 */
    private BigDecimal settlementAmount;

    /** 状态(0待结算1已结算) */
    private Integer status;

    /** 结算时间 */
    private LocalDateTime settlementTime;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
