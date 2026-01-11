package com.artmuseum.vo;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 联合展览VO
 */
@Data
public class JointExhibitionVO {

    private Long id;

    private String name;

    private String theme;

    private String description;

    private Long initiatorMuseumId;

    private String initiatorMuseumName;

    private LocalDate startDate;

    private LocalDate endDate;

    private Integer status;

    private String statusText;

    private LocalDateTime createTime;

    /**
     * 成员列表
     */
    private List<JointExhibitionMemberVO> members;
}
