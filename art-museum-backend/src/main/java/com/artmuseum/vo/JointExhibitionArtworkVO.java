package com.artmuseum.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class JointExhibitionArtworkVO {
    private Long id;
    private Long jointExhibitionId;
    private Long artworkId;
    private String artworkName;
    private String artworkCover;
    private Long museumId;
    private String museumName;
    private Integer status;
    private String statusText;
    private LocalDateTime submitTime;
    private LocalDateTime createTime;
}
