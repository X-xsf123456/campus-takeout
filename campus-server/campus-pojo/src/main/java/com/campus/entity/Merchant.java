package com.campus.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商家（校园餐厅/档口）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Merchant implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String name;

    private String logo;

    private String description;

    private String address;

    private String phone;

    private String businessHours;

    private BigDecimal deliveryFee;

    private BigDecimal minAmount;

    private BigDecimal rating;

    // 0休息 1营业
    private Integer status;

    // 软删除 0正常 1已删除
    private Integer deleted;

    private Integer sort;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    // 非数据库字段：月售单量
    private Integer monthSales;
}
