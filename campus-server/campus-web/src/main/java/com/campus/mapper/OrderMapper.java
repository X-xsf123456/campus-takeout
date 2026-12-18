package com.campus.mapper;

import com.github.pagehelper.Page;
import com.campus.dto.GoodsSalesDTO;
import com.campus.dto.OrdersPageQueryDTO;
import com.campus.entity.Orders;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface OrderMapper {

    /**
     * 插入订单数据
     */
    void insert(Orders orders);

    /**
     * 根据订单号和用户id查询订单
     */
    @Select("select * from orders where number = #{orderNumber} and user_id= #{userId}")
    Orders getByNumberAndUserId(@Param("orderNumber") String orderNumber, @Param("userId") Long userId);

    /**
     * 修改订单信息
     */
    void update(Orders orders);

    /**
     * 分页条件查询并按下单时间排序
     */
    Page<Orders> pageQuery(OrdersPageQueryDTO ordersPageQueryDTO);

    /**
     * 根据id查询订单
     */
    @Select("select * from orders where id=#{id}")
    Orders getById(Long id);

    /**
     * 根据状态统计订单数量（可按商家过滤）
     */
    @Select("<script>select count(id) from orders where 1=1 " +
            "<if test='status != null'> and status = #{status} </if>" +
            "<if test='merchantId != null'> and merchant_id = #{merchantId} </if>" +
            "</script>")
    Integer countStatus(@Param("status") Integer status, @Param("merchantId") Long merchantId);

    /**
     * 用户端各状态订单数量
     */
    @Select("select status, count(*) as count from orders where user_id = #{userId} and user_deleted = 0 group by status")
    List<Map<String, Object>> countByUserStatus(@Param("userId") Long userId);

    /**
     * 根据订单状态和下单时间查询订单
     */
    @Select("select * from orders where status = #{status} and order_time < #{orderTime}")
    List<Orders> getByStatusAndOrderTimeLT(@Param("status") Integer status, @Param("orderTime") LocalDateTime orderTime);

    /**
     * 根据动态条件统计营业额数据
     */
    Double sumByMap(Map map);

    /**
     * 根据动态条件统计订单数量
     */
    Integer countByMap(Map map);

    /**
     * 统计指定时间区间内的销量排名前10
     */
    List<GoodsSalesDTO> getSalesTop10(@Param("begin") LocalDateTime begin, @Param("end") LocalDateTime end, @Param("merchantId") Long merchantId);

    /**
     * 骑手抢单：只有已接单且未被分配的订单可以抢
     */
    @Update("update orders set rider_id = #{riderId}, status = 4, delivery_time = null where id = #{id} and status = 3 and (rider_id is null or rider_id = #{riderId})")
    int grabOrder(@Param("id") Long id, @Param("riderId") Long riderId);

    /**
     * 商家/管理员派单
     */
    @Update("update orders set rider_id = #{riderId} where id = #{id}")
    void assignRider(@Param("id") Long id, @Param("riderId") Long riderId);

    /**
     * 骑手大厅：已接单且未被抢的订单
     */
    @Select("select o.*, m.name as merchantName from orders o left join merchant m on o.merchant_id = m.id " +
            "where o.status = 3 and o.rider_id is null order by o.order_time asc limit 50")
    List<Orders> riderPool();

    /**
     * 骑手当前配送订单
     */
    @Select("select o.*, m.name as merchantName from orders o left join merchant m on o.merchant_id = m.id " +
            "where o.rider_id = #{riderId} and o.status in (3,4) order by o.order_time asc")
    List<Orders> riderOrders(@Param("riderId") Long riderId);
}
