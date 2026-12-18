package com.campus.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * C端用户QQ邮箱验证码登录
 */
@Data
public class UserEmailCodeLoginDTO implements Serializable {

    private String email;

    private String code;
}
