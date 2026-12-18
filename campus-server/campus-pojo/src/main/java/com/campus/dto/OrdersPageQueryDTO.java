package com.campus.dto;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class OrdersPageQueryDTO implements Serializable {

    private int page;

    private int pageSize;

    private String number;

    private String phone;

    private Integer status;

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime beginTime;

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    private Long userId;

    //商家id（管理员筛选用；商家账号会被后端强制覆盖）
    private Long merchantId;

    //配送员id（骑手查看自己的订单）
    private Long riderId;

    //0 只查询用户未删除的订单；管理员/商家不传，查看全部
    private Integer userDeleted;

}
