package com.campus.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class CouponPageQueryDTO implements Serializable {

    private int page;

    private int pageSize;

    private String name;

    private Integer type;

    private Integer status;
}
