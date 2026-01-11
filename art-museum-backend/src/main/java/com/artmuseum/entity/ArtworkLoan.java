package com.artmuseum.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 艺术品借出记录实体
 */
@Data
@TableName("biz_artwork_loan")
public class ArtworkLoan {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 艺术品ID */
    private Long artworkId;

    /** 借出美术馆ID */
    private Long fromMuseumId;

    /** 借入美术馆ID */
    private Long toMuseumId;

    /** 关联展览ID */
    private Long exhibitionId;

    /** 借出日期 */
    private LocalDate loanDate;

    /** 归还日期 */
    private LocalDate returnDate;

    /** 预计归还日期 */
    private LocalDate expectedReturnDate;

    /** 状态(1借出中2已归还) */
    private Integer status;

    /** 备注 */
    private String remark;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
