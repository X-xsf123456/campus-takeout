package com.campus.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CouponVO implements Serializable {

    private Long id;

    private String name;

    private Integer type;

    private BigDecimal amount;

    private BigDecimal minAmount;

    private Integer total;

    private Integer received;

    private Integer perLimit;

    private Long merchantId;

    private String merchantName;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private Integer status;

    private String description;

    // 当前用户是否已领取
    private Boolean userReceived;

    // 当前用户已领取数量
    private Integer userReceivedCount;
}
