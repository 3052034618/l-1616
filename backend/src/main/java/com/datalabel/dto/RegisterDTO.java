package com.datalabel.dto;

import com.datalabel.enums.RoleEnum;
import lombok.Data;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class RegisterDTO {

    @NotBlank(message = "用户名不能为空")
    private String username;

    @NotBlank(message = "密码不能为空")
    private String password;

    private String realName;

    @Email(message = "邮箱格式不正确")
    private String email;

    private String phone;

    @NotNull(message = "角色不能为空")
    private RoleEnum role;

    private String avatar;

    private String skills;

    private Integer experienceLevel;
}
