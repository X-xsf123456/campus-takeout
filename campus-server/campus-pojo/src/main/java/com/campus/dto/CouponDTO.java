package com.campus.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CouponDTO implements Serializable {

    private Long id;

    private String name;

    // 1满减券 2折扣券
    private Integer type;

    // 满减金额 或 折扣率(0.9)
    private BigDecimal amount;

    private BigDecimal minAmount;

    private Integer total;

    private Integer perLimit;

    private Long merchantId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    private Integer status;

    private String description;
}
