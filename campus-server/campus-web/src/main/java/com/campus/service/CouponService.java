package com.campus.service;

import com.campus.dto.CouponDTO;
import com.campus.dto.CouponPageQueryDTO;
import com.campus.result.PageResult;
import com.campus.vo.CouponVO;
import com.campus.vo.MyCouponVO;

import java.math.BigDecimal;
import java.util.List;

public interface CouponService {

    PageResult pageQuery(CouponPageQueryDTO queryDTO);

    void save(CouponDTO couponDTO);

    void update(CouponDTO couponDTO);

    void updateStatus(Long id, Integer status);

    void deleteCoupons(List<Long> ids);

    /**
     * 用户端可领取的优惠券
     */
    List<CouponVO> listAvailable(Long userId);

    /**
     * 用户领取优惠券
     */
    void receive(Long couponId, Long userId);

    /**
     * 我的优惠券
     */
    List<MyCouponVO> myCoupons(Long userId, Integer status);

    /**
     * 结算页可用优惠券（返回计算好的优惠金额）
     */
    List<MyCouponVO> availableForOrder(Long userId, Long merchantId, BigDecimal amount);

    /**
     * 校验优惠券并返回优惠金额
     */
    BigDecimal calculateDiscount(Long userCouponId, Long userId, Long merchantId, BigDecimal amount);

    /**
     * 标记优惠券已使用
     */
    void markUsed(Long userCouponId, Long userId, Long orderId);

    /**
     * 管理端统计
     */
    java.util.Map<String, Object> stats(Long couponId);
}
