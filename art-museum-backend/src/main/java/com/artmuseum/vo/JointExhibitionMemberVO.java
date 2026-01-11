package com.artmuseum.vo;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 联合展览成员VO
 */
@Data
public class JointExhibitionMemberVO {

    private Long id;

    private Long jointExhibitionId;

    private Long museumId;

    private String museumName;

    /**
     * 角色: 1-发起方, 2-参与方
     */
    private Integer role;

    private String roleText;

    /**
     * 状态: 0-待确认, 1-已确认, 2-已拒绝
     */
    private Integer status;

    private String statusText;

    private LocalDateTime createTime;
}
