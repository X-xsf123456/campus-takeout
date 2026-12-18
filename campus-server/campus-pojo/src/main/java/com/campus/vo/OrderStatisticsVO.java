package com.campus.vo;

import lombok.Data;
import java.io.Serializable;

@Data
public class OrderStatisticsVO implements Serializable {
    //待接单数量
    private Integer toBeConfirmed;

    //已接单数量
    private Integer confirmed;

    //派送中数量
    private Integer deliveryInProgress;

    //待付款数量
    private Integer pendingPayment;

    //已完成数量
    private Integer completed;

    //已取消数量
    private Integer cancelled;

    //全部数量
    private Integer all;
}
