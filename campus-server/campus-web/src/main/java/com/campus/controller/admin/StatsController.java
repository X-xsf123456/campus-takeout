package com.campus.controller.admin;

import com.campus.annotation.RequireRole;
import com.campus.constant.RoleConstant;
import com.campus.context.BaseContext;
import com.campus.result.Result;
import com.campus.service.StatsService;
import com.campus.service.WorkspaceService;
import com.campus.vo.DashboardVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 数据可视化统计接口（ECharts 数据源）
 */
@RestController
@RequestMapping("/admin/stats")
@Api(tags = "数据统计可视化接口")
@RequireRole({RoleConstant.ADMIN, RoleConstant.MERCHANT})
public class StatsController {

    @Autowired
    private StatsService statsService;
    @Autowired
    private WorkspaceService workspaceService;

    private Long scopeMerchant(Long merchantId) {
        return RoleConstant.isMerchant(BaseContext.getRole())
                ? BaseContext.getMerchantId() : merchantId;
    }

    @GetMapping("/dashboard")
    @ApiOperation("首页概览数据")
    public Result<DashboardVO> dashboard() {
        return Result.success(workspaceService.getDashboard(scopeMerchant(null)));
    }

    @GetMapping("/turnover")
    @ApiOperation("营业额与订单趋势")
    public Result<Map<String, Object>> turnover(
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate begin,
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate end,
            Long merchantId) {
        return Result.success(statsService.turnoverTrend(begin, end, scopeMerchant(merchantId)));
    }

    @GetMapping("/orders")
    @ApiOperation("订单量趋势")
    public Result<Map<String, Object>> orders(
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate begin,
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate end,
            Long merchantId) {
        return Result.success(statsService.orderTrend(begin, end, scopeMerchant(merchantId)));
    }

    @GetMapping("/users")
    @ApiOperation("用户增长")
    public Result<Map<String, Object>> users(
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate begin,
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate end) {
        return Result.success(statsService.userGrowth(begin, end));
    }

    @GetMapping("/orderStatus")
    @ApiOperation("订单状态分布")
    public Result<List<Map<String, Object>>> orderStatus(Long merchantId) {
        return Result.success(statsService.orderStatusDistribution(scopeMerchant(merchantId)));
    }

    @GetMapping("/merchantRanking")
    @ApiOperation("商家营业额排行")
    public Result<List<Map<String, Object>>> merchantRanking(
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate begin,
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate end) {
        return Result.success(statsService.merchantRanking(begin, end));
    }

    @GetMapping("/categorySales")
    @ApiOperation("分类销量")
    public Result<List<Map<String, Object>>> categorySales(
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate begin,
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate end) {
        return Result.success(statsService.categorySales(begin, end));
    }

    @GetMapping("/topDishes")
    @ApiOperation("热销菜品 Top10")
    public Result<List<Map<String, Object>>> topDishes(
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate begin,
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate end,
            Long merchantId) {
        return Result.success(statsService.topDishes(begin, end, scopeMerchant(merchantId)));
    }

    @GetMapping("/riderRanking")
    @ApiOperation("骑手配送排行")
    public Result<List<Map<String, Object>>> riderRanking(
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate begin,
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate end) {
        return Result.success(statsService.riderRanking(begin, end));
    }
}
