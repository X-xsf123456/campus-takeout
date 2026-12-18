package com.campus.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class MerchantPageQueryDTO implements Serializable {

    private int page;

    private int pageSize;

    private String name;

    private Integer status;
}
