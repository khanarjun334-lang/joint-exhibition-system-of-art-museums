package com.artmuseum.vo;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 用户VO
 */
@Data
public class UserVO {

    private Long id;

    private String username;

    private String nickname;

    private String email;

    private String phone;

    private String avatar;

    private String role;

    private Long museumId;

    private String museumName;

    private Integer status;

    private LocalDateTime createTime;
}
