package com.campus.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 管理端工作台 / 首页统计
 */
@Data
public class DashboardVO implements Serializable {

    // 今日营业额
    private BigDecimal todayTurnover;

    // 今日订单量
    private Integer todayOrders;

    // 今日新增用户
    private Integer todayNewUsers;

    // 今日新增订单较昨日增长率(%)
    private BigDecimal orderGrowth;

    // 有效用户总数
    private Integer totalUsers;

    // 商家总数
    private Integer totalMerchants;

    // 待接单订单数
    private Integer pendingOrders;

    // 派送中订单数
    private Integer deliveringOrders;

    // 库存预警商品数
    private Integer lowStockCount;

    // 本月营业额
    private BigDecimal monthTurnover;

    // 订单完成率(%)
    private BigDecimal completionRate;

    // 客单价
    private BigDecimal avgOrderAmount;

    // 平均评分
    private BigDecimal avgRating;
}
