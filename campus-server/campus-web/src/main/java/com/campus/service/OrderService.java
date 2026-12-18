package com.campus.service;

import com.campus.dto.*;
import com.campus.entity.Orders;
import com.campus.result.PageResult;
import com.campus.vo.OrderPaymentVO;
import com.campus.vo.OrderStatisticsVO;
import com.campus.vo.OrderSubmitVO;
import com.campus.vo.OrderVO;

import java.util.List;
import java.util.Map;

public interface OrderService {

    /**
     * 用户下单（校验库存、优惠券，扣减库存）
     */
    OrderSubmitVO submitOrder(OrdersSubmitDTO ordersSubmitDTO);

    /**
     * 模拟支付
     */
    OrderPaymentVO payment(OrdersPaymentDTO ordersPaymentDTO);

    /**
     * 用户端订单分页查询
     */
    PageResult pageQuery4User(int page, int pageSize, Integer status);

    /**
     * 用户从“我的订单”删除订单（软删除，不影响商家和管理端）
     */
    void userDeleteOrder(Long id);

    /**
     * 用户端各状态订单数量 + 未完成总数
     */
    Map<String, Integer> countByUserStatus(Long userId);

    /**
     * 查询订单详情（含状态跟踪、评价）
     */
    OrderVO details(Long id);

    /**
     * 用户取消订单
     */
    void userCancelById(Long id);

    /**
     * 再来一单
     */
    void repetition(Long id);

    /**
     * 管理端条件搜索订单
     */
    PageResult conditionSearch(OrdersPageQueryDTO ordersPageQueryDTO);

    /**
     * 各个状态的订单数量统计
     */
    OrderStatisticsVO statistics(Long merchantId);

    /**
     * 商家接单
     */
    void confirm(OrdersConfirmDTO ordersConfirmDTO);

    /**
     * 商家拒单
     */
    void rejection(OrdersRejectionDTO ordersRejectionDTO);

    /**
     * 管理端取消订单
     */
    void cancel(OrdersCancelDTO ordersCancelDTO);

    /**
     * 派送订单（管理员/商家）
     */
    void delivery(Long id);

    /**
     * 完成订单
     */
    void complete(Long id);

    /**
     * 客户催单
     */
    void reminder(Long id);

    /**
     * 骑手抢单：已接单 -> 派送中
     */
    void grab(Long id);

    /**
     * 骑手送达
     */
    void riderComplete(Long id);

    /**
     * 分配骑手
     */
    void assignRider(Long id, Long riderId);

    /**
     * 骑手大厅：待抢单订单
     */
    List<Orders> riderPool();

    /**
     * 骑手我的配送
     */
    List<Orders> riderMine();

    /**
     * 订单超时未支付自动取消
     */
    void cancelTimeout();

    /**
     * 管理端查看订单跟踪
     */
    List<com.campus.entity.OrderTracking> tracking(Long orderId);
}
