package com.campus.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class EmployeeDTO implements Serializable {

    private Long id;

    private String username;

    private String name;

    private String phone;

    private String sex;

    private String idNumber;

    private String avatar;

    //角色 1管理员 2商家 3配送员
    private Integer role;

    //所属商家
    private Long merchantId;

    //状态
    private Integer status;

}
