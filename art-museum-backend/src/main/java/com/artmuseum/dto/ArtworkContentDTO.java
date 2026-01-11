package com.artmuseum.dto;

import lombok.Data;
import javax.validation.constraints.NotNull;

@Data
public class ArtworkContentDTO {
    private Long id;

    @NotNull(message = "艺术品ID不能为空")
    private Long artworkId;

    @NotNull(message = "模板ID不能为空")
    private Long templateId;

    private Long artistId;
    private String contentData;
    private Integer published;
}
