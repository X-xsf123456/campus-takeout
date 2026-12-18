package com.campus.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 管理员为员工设置新密码
 */
@Data
public class EmployeePasswordDTO implements Serializable {

    private Long id;

    private String password;
}
