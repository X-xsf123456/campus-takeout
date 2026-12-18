package com.campus.mapper;

import com.campus.vo.ReminderVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface BadgeMapper {

    @Select("<script>"
            + "select count(*) from orders where status = 2 "
            + "<if test='merchantId != null'> and merchant_id = #{merchantId}</if>"
            + "</script>")
    Integer pendingOrders(@Param("merchantId") Long merchantId);

    @Select("<script>"
            + "select count(*) from dish where status = 1 and stock &lt;= warning_stock "
            + "<if test='merchantId != null'> and merchant_id = #{merchantId}</if>"
            + "</script>")
    Integer warningStock(@Param("merchantId") Long merchantId);

    @Select("<script>"
            + "select count(*) from review where (reply is null or reply = '') "
            + "<if test='merchantId != null'> and merchant_id = #{merchantId}</if>"
            + "</script>")
    Integer pendingReviews(@Param("merchantId") Long merchantId);

    @Select("select count(*) from orders where status = 3 and rider_id is null")
    Integer riderPool();

    @Select("select count(*) from orders where status = 4 and rider_id = #{riderId}")
    Integer riderMine(@Param("riderId") Long riderId);

    @Select("<script>"
            + "select t.id, t.order_id as orderId, o.number as orderNumber, t.content, t.create_time as createTime "
            + "from order_tracking t join orders o on o.id = t.order_id "
            + "where t.operator_type = 'USER' and t.content like '用户催单%' and t.acknowledged = 0 "
            + "<if test='merchantId != null'> and o.merchant_id = #{merchantId}</if> "
            + "order by t.id desc limit 10"
            + "</script>")
    List<ReminderVO> recentReminders(@Param("merchantId") Long merchantId);

    @Update("<script>"
            + "update order_tracking t join orders o on o.id = t.order_id "
            + "set t.acknowledged = 1 where t.id = #{id} "
            + "<if test='merchantId != null'> and o.merchant_id = #{merchantId}</if>"
            + "</script>")
    int acknowledgeReminder(@Param("id") Long id, @Param("merchantId") Long merchantId);
}
