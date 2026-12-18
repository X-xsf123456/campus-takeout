package com.campus.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 优惠券
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Coupon implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String name;

    // 1满减券 2折扣券
    private Integer type;

    // 满减金额 / 折扣率
    private BigDecimal amount;

    private BigDecimal minAmount;

    private Integer total;

    private Integer received;

    private Integer perLimit;

    private Long merchantId;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    // 0停用 1启用
    private Integer status;

    private String description;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
