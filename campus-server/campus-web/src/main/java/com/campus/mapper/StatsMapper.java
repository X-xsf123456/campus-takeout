package com.campus.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 数据可视化统计（ECharts 数据源）
 */
@Mapper
public interface StatsMapper {

    /**
     * 每日营业额（已完成订单）
     */
    @Select("<script>" +
            "select date_format(order_time,'%m-%d') as date, ifnull(sum(amount),0) as amount, count(*) as orders " +
            "from orders where status = 5 and order_time &gt;= #{begin} and order_time &lt; #{end} " +
            "<if test='merchantId != null'> and merchant_id = #{merchantId} </if>" +
            "group by date_format(order_time,'%m-%d') order by date_format(order_time,'%m-%d')" +
            "</script>")
    List<Map<String, Object>> turnoverByDay(@Param("begin") LocalDateTime begin,
                                            @Param("end") LocalDateTime end,
                                            @Param("merchantId") Long merchantId);

    /**
     * 每日订单量（按下单时间）
     */
    @Select("<script>" +
            "select date_format(order_time,'%m-%d') as date, count(*) as count " +
            "from orders where order_time &gt;= #{begin} and order_time &lt; #{end} " +
            "<if test='merchantId != null'> and merchant_id = #{merchantId} </if>" +
            "group by date_format(order_time,'%m-%d') order by date_format(order_time,'%m-%d')" +
            "</script>")
    List<Map<String, Object>> ordersByDay(@Param("begin") LocalDateTime begin,
                                          @Param("end") LocalDateTime end,
                                          @Param("merchantId") Long merchantId);

    /**
     * 每日新增用户
     */
    @Select("select date_format(create_time,'%m-%d') as date, count(*) as count " +
            "from user where create_time >= #{begin} and create_time < #{end} " +
            "group by date_format(create_time,'%m-%d') order by date_format(create_time,'%m-%d')")
    List<Map<String, Object>> usersByDay(@Param("begin") LocalDateTime begin,
                                         @Param("end") LocalDateTime end);

    /**
     * 订单状态分布
     */
    @Select("<script>" +
            "select status, count(*) as count from orders " +
            "<where><if test='merchantId != null'> merchant_id = #{merchantId} </if></where>" +
            "group by status order by status" +
            "</script>")
    List<Map<String, Object>> orderStatusDistribution(@Param("merchantId") Long merchantId);

    /**
     * 商家营业额排行
     */
    @Select("<script>" +
            "select o.merchant_id as merchantId, m.name as name, ifnull(sum(o.amount),0) as amount, count(*) as orders " +
            "from orders o join merchant m on o.merchant_id = m.id " +
            "where o.status = 5 and o.order_time &gt;= #{begin} and o.order_time &lt; #{end} " +
            "group by o.merchant_id, m.name order by amount desc limit 10" +
            "</script>")
    List<Map<String, Object>> merchantRanking(@Param("begin") LocalDateTime begin,
                                              @Param("end") LocalDateTime end);

    /**
     * 分类销量
     */
    @Select("select c.name, ifnull(sum(od.number),0) as count " +
            "from order_detail od join orders o on od.order_id = o.id " +
            "join dish d on od.dish_id = d.id join category c on d.category_id = c.id " +
            "where o.status = 5 and o.order_time >= #{begin} and o.order_time < #{end} " +
            "group by c.id, c.name order by count desc")
    List<Map<String, Object>> categorySales(@Param("begin") LocalDateTime begin,
                                            @Param("end") LocalDateTime end);

    /**
     * 骑手配送排行
     */
    @Select("select e.name, count(*) as count from orders o join employee e on o.rider_id = e.id " +
            "where o.status = 5 and o.order_time >= #{begin} and o.order_time < #{end} " +
            "group by e.id, e.name order by count desc limit 10")
    List<Map<String, Object>> riderRanking(@Param("begin") LocalDateTime begin,
                                           @Param("end") LocalDateTime end);
}
