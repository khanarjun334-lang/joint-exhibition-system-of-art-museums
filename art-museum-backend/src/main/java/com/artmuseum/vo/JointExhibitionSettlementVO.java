package com.artmuseum.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class JointExhibitionSettlementVO {
    private Long id;
    private Long jointExhibitionId;
    private Long museumId;
    private String museumName;
    private BigDecimal totalIncome;
    private BigDecimal totalExpense;
    private BigDecimal settlementAmount;
    private Integer status;
    private String statusText;
    private LocalDateTime settlementTime;
    private LocalDateTime createTime;
}
