package com.campus.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class DishPageQueryDTO implements Serializable {

    private int page;

    private int pageSize;

    private String name;

    //分类id
    private Long categoryId;

    //状态 0表示停售 1表示起售
    private Integer status;

    //商家id（管理员筛选用；商家账号会被后端强制覆盖）
    private Long merchantId;

    //只看库存预警
    private Boolean warningOnly;

}
