package com.campus.vo;

import com.campus.entity.OrderDetail;
import com.campus.entity.OrderTracking;
import com.campus.entity.Orders;
import com.campus.entity.Review;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderVO extends Orders implements Serializable {

    //订单菜品信息
    private String orderDishes;

    //订单详情
    private List<OrderDetail> orderDetailList;

    //订单状态跟踪
    private List<OrderTracking> trackingList;

    //订单评价
    private Review review;

}
