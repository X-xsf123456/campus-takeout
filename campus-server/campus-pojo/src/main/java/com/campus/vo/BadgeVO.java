package com.campus.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 管理端菜单红点数量
 */
@Data
public class BadgeVO implements Serializable {

    /** 待接单订单数 */
    private Integer pendingOrders = 0;

    /** 库存预警菜品数 */
    private Integer warningStock = 0;

    /** 未回复评价数 */
    private Integer pendingReviews = 0;

    /** 骑手可抢订单数 */
    private Integer riderPool = 0;

    /** 骑手配送中订单数 */
    private Integer riderMine = 0;

    /** 未读沟通消息数 */
    private Integer chatUnread = 0;
}
