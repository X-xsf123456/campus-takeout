package com.campus.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 订单状态跟踪
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderTracking implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Long orderId;

    private Integer status;

    private String content;

    // USER / MERCHANT / RIDER / ADMIN / SYSTEM
    private String operatorType;

    private Long operatorId;

    private LocalDateTime createTime;
}
