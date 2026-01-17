package com.artmuseum.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Min;
import java.time.LocalDate;

/**
 * 预约DTO
 */
@Data
public class ReservationDTO {

    private Long id;

    @NotNull(message = "展览不能为空")
    private Long exhibitionId;

    @NotNull(message = "参观日期不能为空")
    private LocalDate visitDate;

    @NotBlank(message = "参观人姓名不能为空")
    private String visitorName;

    @NotBlank(message = "参观人电话不能为空")
    private String visitorPhone;

    @NotNull(message = "参观人数不能为空")
    @Min(value = 1, message = "参观人数至少为1")
    private Integer visitorCount;

    /**
     * 参观时段（如：10:00-12:00）
     */
    private String visitTime;

    /**
     * 预约备注
     */
    private String remarks;
}
