package com.campus.service.impl;

import com.campus.dto.GoodsSalesDTO;
import com.campus.mapper.OrderMapper;
import com.campus.mapper.StatsMapper;
import com.campus.mapper.UserMapper;
import com.campus.service.StatsService;
import com.campus.service.WorkspaceService;
import com.campus.vo.DashboardVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class StatsServiceImpl implements StatsService {

    @Autowired
    private StatsMapper statsMapper;
    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private WorkspaceService workspaceService;

    @Override
    public DashboardVO dashboard(Long merchantId) {
        return workspaceService.getDashboard(merchantId);
    }

    private List<String> dateList(LocalDate begin, LocalDate end) {
        List<String> dates = new ArrayList<>();
        LocalDate cursor = begin;
        while (!cursor.isAfter(end)) {
            dates.add(String.format("%02d-%02d", cursor.getMonthValue(), cursor.getDayOfMonth()));
            cursor = cursor.plusDays(1);
        }
        return dates;
    }

    private Map<String, Map<String, Object>> index(List<Map<String, Object>> rows) {
        Map<String, Map<String, Object>> map = new HashMap<>();
        for (Map<String, Object> row : rows) {
            map.put(String.valueOf(row.get("date")), row);
        }
        return map;
    }

    @Override
    public Map<String, Object> turnoverTrend(LocalDate begin, LocalDate end, Long merchantId) {
        LocalDateTime beginTime = begin.atStartOfDay();
        LocalDateTime endTime = end.plusDays(1).atStartOfDay();
        List<Map<String, Object>> rows = statsMapper.turnoverByDay(beginTime, endTime, merchantId);
        Map<String, Map<String, Object>> byDate = index(rows);

        List<String> dates = dateList(begin, end);
        List<Object> turnover = new ArrayList<>();
        List<Object> orders = new ArrayList<>();
        for (String date : dates) {
            Map<String, Object> row = byDate.get(date);
            turnover.add(row == null ? 0 : row.get("amount"));
            orders.add(row == null ? 0 : row.get("orders"));
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("dates", dates);
        result.put("turnover", turnover);
        result.put("orders", orders);
        return result;
    }

    @Override
    public Map<String, Object> orderTrend(LocalDate begin, LocalDate end, Long merchantId) {
        LocalDateTime beginTime = begin.atStartOfDay();
        LocalDateTime endTime = end.plusDays(1).atStartOfDay();
        List<Map<String, Object>> rows = statsMapper.ordersByDay(beginTime, endTime, merchantId);
        Map<String, Map<String, Object>> byDate = index(rows);

        List<String> dates = dateList(begin, end);
        List<Object> orders = new ArrayList<>();
        for (String date : dates) {
            Map<String, Object> row = byDate.get(date);
            orders.add(row == null ? 0 : row.get("count"));
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("dates", dates);
        result.put("orders", orders);
        return result;
    }

    @Override
    public Map<String, Object> userGrowth(LocalDate begin, LocalDate end) {
        LocalDateTime beginTime = begin.atStartOfDay();
        LocalDateTime endTime = end.plusDays(1).atStartOfDay();
        List<Map<String, Object>> rows = statsMapper.usersByDay(beginTime, endTime);
        Map<String, Map<String, Object>> byDate = index(rows);

        List<String> dates = dateList(begin, end);
        List<Object> newUsers = new ArrayList<>();
        List<Integer> totalUsers = new ArrayList<>();
        Map<String, Object> countMap = new HashMap<>();
        for (LocalDate cursor = begin; !cursor.isAfter(end); cursor = cursor.plusDays(1)) {
            String date = String.format("%02d-%02d", cursor.getMonthValue(), cursor.getDayOfMonth());
            Map<String, Object> row = byDate.get(date);
            newUsers.add(row == null ? 0 : row.get("count"));

            countMap.clear();
            countMap.put("end", cursor.plusDays(1).atStartOfDay());
            Integer total = userMapper.countByMap(countMap);
            totalUsers.add(total == null ? 0 : total);
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("dates", dates);
        result.put("newUsers", newUsers);
        result.put("totalUsers", totalUsers);
        return result;
    }

    @Override
    public List<Map<String, Object>> orderStatusDistribution(Long merchantId) {
        return statsMapper.orderStatusDistribution(merchantId);
    }

    @Override
    public List<Map<String, Object>> merchantRanking(LocalDate begin, LocalDate end) {
        return statsMapper.merchantRanking(begin.atStartOfDay(), end.plusDays(1).atStartOfDay());
    }

    @Override
    public List<Map<String, Object>> categorySales(LocalDate begin, LocalDate end) {
        return statsMapper.categorySales(begin.atStartOfDay(), end.plusDays(1).atStartOfDay());
    }

    @Override
    public List<Map<String, Object>> topDishes(LocalDate begin, LocalDate end, Long merchantId) {
        List<GoodsSalesDTO> list = orderMapper.getSalesTop10(
                begin.atStartOfDay(), end.plusDays(1).atStartOfDay(), merchantId);
        List<Map<String, Object>> result = new ArrayList<>();
        for (GoodsSalesDTO dto : list) {
            Map<String, Object> item = new HashMap<>();
            item.put("name", dto.getName());
            item.put("value", dto.getNumber());
            result.add(item);
        }
        return result;
    }

    @Override
    public List<Map<String, Object>> riderRanking(LocalDate begin, LocalDate end) {
        return statsMapper.riderRanking(begin.atStartOfDay(), end.plusDays(1).atStartOfDay());
    }
}
