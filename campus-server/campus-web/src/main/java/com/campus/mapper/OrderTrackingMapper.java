package com.campus.mapper;

import com.campus.entity.OrderTracking;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface OrderTrackingMapper {

    @Insert("insert into order_tracking (order_id, status, content, operator_type, operator_id, create_time) " +
            "values (#{orderId}, #{status}, #{content}, #{operatorType}, #{operatorId}, #{createTime})")
    void insert(OrderTracking orderTracking);

    @Select("select * from order_tracking where order_id = #{orderId} order by create_time asc, id asc")
    List<OrderTracking> listByOrderId(Long orderId);
}
