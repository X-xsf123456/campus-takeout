package com.campus.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * QQ邮箱找回密码
 */
@Data
public class UserResetPasswordDTO implements Serializable {

    private String email;

    private String code;

    private String password;

    private String confirmPassword;
}
