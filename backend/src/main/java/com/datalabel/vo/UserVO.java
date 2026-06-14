package com.datalabel.vo;

import com.datalabel.enums.RoleEnum;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserVO {

    private Long id;

    private String username;

    private String realName;

    private String email;

    private String phone;

    private RoleEnum role;

    private String roleDesc;

    private String avatar;

    private Integer creditScore;

    private Integer status;

    private String skills;

    private Integer experienceLevel;

    private Integer totalTaskCount;

    private Double avgAccuracy;

    private LocalDateTime createTime;
}
