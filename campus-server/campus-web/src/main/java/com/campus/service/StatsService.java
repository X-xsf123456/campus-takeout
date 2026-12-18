package com.campus.service;

import com.campus.vo.DashboardVO;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface StatsService {

    /**
     * 管理端/商家端首页概览
     */
    DashboardVO dashboard(Long merchantId);

    /**
     * 营业额趋势
     */
    Map<String, Object> turnoverTrend(LocalDate begin, LocalDate end, Long merchantId);

    /**
     * 订单量趋势
     */
    Map<String, Object> orderTrend(LocalDate begin, LocalDate end, Long merchantId);

    /**
     * 用户增长
     */
    Map<String, Object> userGrowth(LocalDate begin, LocalDate end);

    /**
     * 订单状态分布
     */
    List<Map<String, Object>> orderStatusDistribution(Long merchantId);

    /**
     * 商家排行
     */
    List<Map<String, Object>> merchantRanking(LocalDate begin, LocalDate end);

    /**
     * 分类销量
     */
    List<Map<String, Object>> categorySales(LocalDate begin, LocalDate end);

    /**
     * 热销菜品 Top10
     */
    List<Map<String, Object>> topDishes(LocalDate begin, LocalDate end, Long merchantId);

    /**
     * 骑手配送排行
     */
    List<Map<String, Object>> riderRanking(LocalDate begin, LocalDate end);
}
