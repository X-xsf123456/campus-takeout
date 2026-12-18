package com.campus.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * C端用户注册：手机号作为登录账号 + QQ邮箱验证 + 密码
 */
@Data
public class UserRegisterDTO implements Serializable {

    private String phone;

    private String email;

    private String emailCode;

    private String password;

    private String confirmPassword;

    private String name;

    private String sex;

    private String college;
}
