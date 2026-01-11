package com.artmuseum.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ArtworkContentVO {
    private Long id;
    private Long artworkId;
    private String artworkName;
    private String artworkCover;
    private Long templateId;
    private String templateName;
    private String templateCode;
    private Long artistId;
    private String artistName;
    private String contentData;
    private Integer published;
    private LocalDateTime publishTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
