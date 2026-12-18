package com.campus.mapper;

import com.campus.entity.UserCoupon;
import com.campus.vo.MyCouponVO;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface UserCouponMapper {

    @Insert("insert into user_coupon (user_id, coupon_id, status, receive_time) values (#{userId}, #{couponId}, #{status}, #{receiveTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(UserCoupon userCoupon);

    @Select("select * from user_coupon where id = #{id}")
    UserCoupon getById(Long id);

    /**
     * 我的优惠券（可按状态筛选）
     */
    @Select("<script>" +
            "select uc.id, uc.coupon_id as couponId, c.name, c.type, c.amount, c.min_amount as minAmount, " +
            "c.merchant_id as merchantId, m.name as merchantName, uc.status, c.start_time as startTime, c.end_time as endTime, " +
            "uc.receive_time as receiveTime, uc.use_time as useTime " +
            "from user_coupon uc join coupon c on uc.coupon_id = c.id " +
            "left join merchant m on c.merchant_id = m.id " +
            "where uc.user_id = #{userId} " +
            "<if test='status != null'> and uc.status = #{status} </if>" +
            "order by uc.status asc, c.end_time asc" +
            "</script>")
    List<MyCouponVO> listByUser(@Param("userId") Long userId, @Param("status") Integer status);

    /**
     * 当前订单可用的优惠券
     */
    @Select("<script>" +
            "select uc.id, uc.coupon_id as couponId, c.name, c.type, c.amount, c.min_amount as minAmount, " +
            "c.merchant_id as merchantId, m.name as merchantName, uc.status, c.start_time as startTime, c.end_time as endTime, " +
            "uc.receive_time as receiveTime, uc.use_time as useTime " +
            "from user_coupon uc join coupon c on uc.coupon_id = c.id " +
            "left join merchant m on c.merchant_id = m.id " +
            "where uc.user_id = #{userId} and uc.status = 0 " +
            "and c.status = 1 and c.start_time &lt;= now() and c.end_time &gt; now() " +
            "and c.min_amount &lt;= #{amount} " +
            "and (c.merchant_id is null or c.merchant_id = #{merchantId}) " +
            "order by c.amount desc" +
            "</script>")
    List<MyCouponVO> listAvailableForOrder(@Param("userId") Long userId,
                                           @Param("merchantId") Long merchantId,
                                           @Param("amount") BigDecimal amount);

    /**
     * 使用优惠券（乐观校验）
     */
    @Update("update user_coupon set status = 1, order_id = #{orderId}, use_time = #{useTime} where id = #{id} and user_id = #{userId} and status = 0")
    int useCoupon(@Param("id") Long id, @Param("userId") Long userId, @Param("orderId") Long orderId, @Param("useTime") LocalDateTime useTime);

    /**
     * 订单取消时退回优惠券
     */
    @Update("update user_coupon set status = 0, order_id = null, use_time = null where order_id = #{orderId} and status = 1")
    void returnByOrderId(Long orderId);

    /**
     * 过期券处理
     */
    @Update("update user_coupon uc join coupon c on uc.coupon_id = c.id set uc.status = 2 where uc.status = 0 and c.end_time < now()")
    int expireCoupons();

    /**
     * 管理端统计：某券的领取/使用情况
     */
    @Select("select count(*) as received, sum(case when status = 1 then 1 else 0 end) as used from user_coupon where coupon_id = #{couponId}")
    Map<String, Object> statsByCoupon(Long couponId);
}
