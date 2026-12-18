package com.campus.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * C端用户密码登录：手机号或QQ邮箱 + 密码
 */
@Data
public class UserPasswordLoginDTO implements Serializable {

    private String account;

    private String password;
}
