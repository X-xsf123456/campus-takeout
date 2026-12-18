package com.campus.service.impl;

import com.campus.constant.StatusConstant;
import com.campus.entity.Orders;
import com.campus.mapper.DishMapper;
import com.campus.mapper.MerchantMapper;
import com.campus.mapper.OrderMapper;
import com.campus.mapper.ReviewMapper;
import com.campus.mapper.SetmealMapper;
import com.campus.mapper.UserMapper;
import com.campus.service.WorkspaceService;
import com.campus.vo.BusinessDataVO;
import com.campus.vo.DashboardVO;
import com.campus.vo.DishOverViewVO;
import com.campus.vo.OrderOverViewVO;
import com.campus.vo.SetmealOverViewVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
public class WorkspaceServiceImpl implements WorkspaceService {

    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private DishMapper dishMapper;
    @Autowired
    private SetmealMapper setmealMapper;
    @Autowired
    private MerchantMapper merchantMapper;
    @Autowired
    private ReviewMapper reviewMapper;

    @Override
    public BusinessDataVO getBusinessData(LocalDateTime begin, LocalDateTime end) {
        Map<String, Object> map = new HashMap<>();
        map.put("begin", begin);
        map.put("end", end);

        Integer totalOrderCount = orderMapper.countByMap(map);

        Map<String, Object> completedMap = new HashMap<>();
        completedMap.put("begin", begin);
        completedMap.put("end", end);
        completedMap.put("status", Orders.COMPLETED);

        Double turnover = orderMapper.sumByMap(completedMap);
        turnover = turnover == null ? 0.0 : turnover;

        Integer validOrderCount = orderMapper.countByMap(completedMap);

        Double unitPrice = 0.0;
        Double orderCompletionRate = 0.0;
        if (totalOrderCount != null && totalOrderCount != 0 && validOrderCount != null && validOrderCount != 0) {
            orderCompletionRate = validOrderCount.doubleValue() / totalOrderCount;
            unitPrice = turnover / validOrderCount;
        }

        Map<String, Object> userMap = new HashMap<>();
        userMap.put("begin", begin);
        userMap.put("end", end);
        Integer newUsers = userMapper.countByMap(userMap);

        return BusinessDataVO.builder()
                .turnover(turnover)
                .validOrderCount(validOrderCount)
                .orderCompletionRate(orderCompletionRate)
                .unitPrice(unitPrice)
                .newUsers(newUsers)
                .build();
    }

    @Override
    public OrderOverViewVO getOrderOverView() {
        LocalDateTime todayBegin = LocalDate.now().atStartOfDay();

        Map<String, Object> map = new HashMap<>();
        map.put("begin", todayBegin);
        map.put("status", Orders.TO_BE_CONFIRMED);
        Integer waitingOrders = orderMapper.countByMap(map);

        map.put("status", Orders.CONFIRMED);
        Integer deliveredOrders = orderMapper.countByMap(map);

        map.put("status", Orders.COMPLETED);
        Integer completedOrders = orderMapper.countByMap(map);

        map.put("status", Orders.CANCELLED);
        Integer cancelledOrders = orderMapper.countByMap(map);

        map.put("status", null);
        Integer allOrders = orderMapper.countByMap(map);

        return OrderOverViewVO.builder()
                .waitingOrders(waitingOrders)
                .deliveredOrders(deliveredOrders)
                .completedOrders(completedOrders)
                .cancelledOrders(cancelledOrders)
                .allOrders(allOrders)
                .build();
    }

    @Override
    public DishOverViewVO getDishOverView() {
        Map<String, Object> map = new HashMap<>();
        map.put("status", StatusConstant.ENABLE);
        Integer sold = dishMapper.countByMap(map);

        map.put("status", StatusConstant.DISABLE);
        Integer discontinued = dishMapper.countByMap(map);

        return DishOverViewVO.builder()
                .sold(sold)
                .discontinued(discontinued)
                .build();
    }

    @Override
    public SetmealOverViewVO getSetmealOverView() {
        Map<String, Object> map = new HashMap<>();
        map.put("status", StatusConstant.ENABLE);
        Integer sold = setmealMapper.countByMap(map);

        map.put("status", StatusConstant.DISABLE);
        Integer discontinued = setmealMapper.countByMap(map);

        return SetmealOverViewVO.builder()
                .sold(sold)
                .discontinued(discontinued)
                .build();
    }

    @Override
    public DashboardVO getDashboard(Long merchantId) {
        LocalDate today = LocalDate.now();
        LocalDateTime todayBegin = today.atStartOfDay();
        LocalDateTime tomorrowBegin = todayBegin.plusDays(1);
        LocalDateTime yesterdayBegin = todayBegin.minusDays(1);
        LocalDateTime monthBegin = today.withDayOfMonth(1).atStartOfDay();

        Map<String, Object> todayMap = new HashMap<>();
        todayMap.put("begin", todayBegin);
        todayMap.put("end", tomorrowBegin);
        if (merchantId != null) {
            todayMap.put("merchantId", merchantId);
        }
        Integer todayOrders = orderMapper.countByMap(todayMap);

        Map<String, Object> todayCompletedMap = new HashMap<>(todayMap);
        todayCompletedMap.put("status", Orders.COMPLETED);
        Double todayTurnover = orderMapper.sumByMap(todayCompletedMap);

        Map<String, Object> yesterdayMap = new HashMap<>();
        yesterdayMap.put("begin", yesterdayBegin);
        yesterdayMap.put("end", todayBegin);
        if (merchantId != null) {
            yesterdayMap.put("merchantId", merchantId);
        }
        Integer yesterdayOrders = orderMapper.countByMap(yesterdayMap);

        Map<String, Object> monthMap = new HashMap<>();
        monthMap.put("begin", monthBegin);
        monthMap.put("end", tomorrowBegin);
        if (merchantId != null) {
            monthMap.put("merchantId", merchantId);
        }
        Integer monthOrders = orderMapper.countByMap(monthMap);

        Map<String, Object> monthCompletedMap = new HashMap<>(monthMap);
        monthCompletedMap.put("status", Orders.COMPLETED);
        Double monthTurnover = orderMapper.sumByMap(monthCompletedMap);
        Integer monthCompleted = orderMapper.countByMap(monthCompletedMap);

        Map<String, Object> userMap = new HashMap<>();
        userMap.put("begin", todayBegin);
        userMap.put("end", tomorrowBegin);
        Integer todayNewUsers = userMapper.countByMap(userMap);
        Integer totalUsers = userMapper.countAll();

        DashboardVO vo = new DashboardVO();
        vo.setTodayOrders(nvl(todayOrders));
        vo.setTodayTurnover(decimal(todayTurnover));
        vo.setTodayNewUsers(nvl(todayNewUsers));
        vo.setTotalUsers(nvl(totalUsers));
        vo.setTotalMerchants(nvl(merchantMapper.countAll()));
        vo.setPendingOrders(nvl(orderMapper.countStatus(Orders.TO_BE_CONFIRMED, merchantId)));
        vo.setDeliveringOrders(nvl(orderMapper.countStatus(Orders.DELIVERY_IN_PROGRESS, merchantId)));
        vo.setLowStockCount(nvl(dishMapper.countLowStock(merchantId)));
        vo.setMonthTurnover(decimal(monthTurnover));

        int yesterday = nvl(yesterdayOrders);
        int todayCount = nvl(todayOrders);
        BigDecimal growth;
        if (yesterday == 0) {
            growth = todayCount == 0 ? BigDecimal.ZERO : new BigDecimal("100.0");
        } else {
            growth = new BigDecimal(todayCount - yesterday)
                    .multiply(new BigDecimal("100"))
                    .divide(new BigDecimal(yesterday), 1, RoundingMode.HALF_UP);
        }
        vo.setOrderGrowth(growth);

        int monthOrderCount = nvl(monthOrders);
        int completedCount = nvl(monthCompleted);
        vo.setCompletionRate(monthOrderCount == 0 ? BigDecimal.ZERO
                : new BigDecimal(completedCount).multiply(new BigDecimal("100"))
                .divide(new BigDecimal(monthOrderCount), 1, RoundingMode.HALF_UP));
        vo.setAvgOrderAmount(completedCount == 0 ? BigDecimal.ZERO
                : decimal(monthTurnover).divide(new BigDecimal(completedCount), 2, RoundingMode.HALF_UP));

        BigDecimal avgRating = reviewMapper.avgRating(merchantId);
        vo.setAvgRating(avgRating == null ? new BigDecimal("5.0") : avgRating.setScale(1, RoundingMode.HALF_UP));
        return vo;
    }

    private Integer nvl(Integer value) {
        return value == null ? 0 : value;
    }

    private BigDecimal decimal(Double value) {
        return value == null ? BigDecimal.ZERO : BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP);
    }
}
