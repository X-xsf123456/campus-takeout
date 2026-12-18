package com.campus.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class MerchantDTO implements Serializable {

    private Long id;

    private String name;

    private String logo;

    private String description;

    private String address;

    private String phone;

    private String businessHours;

    private BigDecimal deliveryFee;

    private BigDecimal minAmount;

    private Integer status;

    private Integer sort;
}
