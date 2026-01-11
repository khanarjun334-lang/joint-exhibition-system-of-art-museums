package com.artmuseum.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class MuseumHallDTO {
    private Long id;
    private Long museumId;
    private String name;
    private String floor;
    private BigDecimal area;
    private Integer capacity;
    private String description;
    private Integer status;
}
