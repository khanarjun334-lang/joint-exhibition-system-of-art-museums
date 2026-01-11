package com.artmuseum.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;

/**
 * 联合展览DTO
 */
@Data
public class JointExhibitionDTO {

    private Long id;

    @NotBlank(message = "联展名称不能为空")
    private String name;

    private String theme;

    private String description;

    @NotNull(message = "发起美术馆不能为空")
    private Long initiatorMuseumId;

    private LocalDate startDate;

    private LocalDate endDate;

    private Integer status;
}
