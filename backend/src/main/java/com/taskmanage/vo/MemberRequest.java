package com.taskmanage.vo;

import lombok.Data;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;

@Data
public class MemberRequest {
    private Long id;

    @NotBlank(message = "用户名不能为空")
    private String username;

    private String password;

    @Email(message = "邮箱格式不正确")
    private String email;

    private String phone;

    private String avatar;

    private String role;

    private Integer status;
}