package com.artmuseum.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class MuseumHallVO {
    private Long id;
    private Long museumId;
    private String museumName;
    private String name;
    private String floor;
    private BigDecimal area;
    private Integer capacity;
    private String description;
    private Integer status;
    private LocalDateTime createTime;
}
