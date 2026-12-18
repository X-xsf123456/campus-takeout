package com.campus.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class MyCouponVO implements Serializable {

    // user_coupon.id
    private Long id;

    private Long couponId;

    private String name;

    private Integer type;

    private BigDecimal amount;

    private BigDecimal minAmount;

    private Long merchantId;

    private String merchantName;

    // 0未使用 1已使用 2已过期
    private Integer status;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private LocalDateTime receiveTime;

    private LocalDateTime useTime;

    // 结算时计算出的优惠金额（可用券列表返回）
    private BigDecimal discount;

    // 是否满足当前订单使用条件
    private Boolean available;
}
