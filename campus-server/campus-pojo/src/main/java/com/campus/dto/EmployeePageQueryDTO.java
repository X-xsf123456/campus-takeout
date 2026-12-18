package com.campus.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class EmployeePageQueryDTO implements Serializable {

    //员工姓名
    private String name;

    //角色
    private Integer role;

    //所属商家
    private Long merchantId;

    //状态
    private Integer status;

    //页码
    private int page;

    //每页显示记录数
    private int pageSize;

}
