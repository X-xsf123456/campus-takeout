package com.campus.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    //微信用户唯一标识（保留字段）
    private String openid;

    //姓名
    private String name;

    //手机号（登录账号）
    private String phone;

    //QQ邮箱
    private String email;

    //登录密码（MD5，不返回给前端）
    @JsonIgnore
    private String password;

    //性别 0 女 1 男
    private String sex;

    //身份证号
    private String idNumber;

    //头像
    private String avatar;

    //学校
    private String school;

    //学院
    private String college;

    //状态 0禁用 1正常
    private Integer status;

    //软删除 0正常 1已删除
    private Integer deleted;

    //注册时间
    private LocalDateTime createTime;
}
