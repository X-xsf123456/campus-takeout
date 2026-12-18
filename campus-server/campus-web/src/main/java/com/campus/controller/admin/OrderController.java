package com.campus.controller.admin;

import com.campus.annotation.RequireRole;
import com.campus.constant.RoleConstant;
import com.campus.dto.OrdersCancelDTO;
import com.campus.dto.OrdersConfirmDTO;
import com.campus.dto.OrdersPageQueryDTO;
import com.campus.dto.OrdersRejectionDTO;
import com.campus.entity.OrderTracking;
import com.campus.entity.Orders;
import com.campus.result.PageResult;
import com.campus.result.Result;
import com.campus.service.OrderService;
import com.campus.vo.OrderStatisticsVO;
import com.campus.vo.OrderVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 订单管理（管理员 / 商家 / 配送员）
 */
@RestController("adminOrderController")
@RequestMapping("/admin/order")
@Slf4j
@Api(tags = "订单管理接口")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @GetMapping("/conditionSearch")
    @ApiOperation("订单搜索")
    @RequireRole({RoleConstant.ADMIN, RoleConstant.MERCHANT, RoleConstant.RIDER})
    public Result<PageResult> conditionSearch(OrdersPageQueryDTO ordersPageQueryDTO) {
        return Result.success(orderService.conditionSearch(ordersPageQueryDTO));
    }

    @GetMapping("/statistics")
    @ApiOperation("各个状态的订单数量统计")
    @RequireRole({RoleConstant.ADMIN, RoleConstant.MERCHANT})
    public Result<OrderStatisticsVO> statistics(Long merchantId) {
        return Result.success(orderService.statistics(merchantId));
    }

    @GetMapping("/details/{id}")
    @ApiOperation("查询订单详情")
    @RequireRole({RoleConstant.ADMIN, RoleConstant.MERCHANT, RoleConstant.RIDER})
    public Result<OrderVO> details(@PathVariable("id") Long id) {
        return Result.success(orderService.details(id));
    }

    @GetMapping("/tracking/{id}")
    @ApiOperation("订单状态跟踪")
    @RequireRole({RoleConstant.ADMIN, RoleConstant.MERCHANT, RoleConstant.RIDER})
    public Result<List<OrderTracking>> tracking(@PathVariable("id") Long id) {
        return Result.success(orderService.tracking(id));
    }

    @PutMapping("/confirm")
    @ApiOperation("接单")
    @RequireRole({RoleConstant.ADMIN, RoleConstant.MERCHANT})
    public Result confirm(@RequestBody OrdersConfirmDTO ordersConfirmDTO) {
        orderService.confirm(ordersConfirmDTO);
        return Result.success();
    }

    @PutMapping("/rejection")
    @ApiOperation("拒单")
    @RequireRole({RoleConstant.ADMIN, RoleConstant.MERCHANT})
    public Result rejection(@RequestBody OrdersRejectionDTO ordersRejectionDTO) {
        orderService.rejection(ordersRejectionDTO);
        return Result.success();
    }

    @PutMapping("/cancel")
    @ApiOperation("取消订单")
    @RequireRole({RoleConstant.ADMIN, RoleConstant.MERCHANT})
    public Result cancel(@RequestBody OrdersCancelDTO ordersCancelDTO) {
        orderService.cancel(ordersCancelDTO);
        return Result.success();
    }

    @PutMapping("/delivery/{id}")
    @ApiOperation("派送订单")
    @RequireRole({RoleConstant.ADMIN, RoleConstant.MERCHANT})
    public Result delivery(@PathVariable("id") Long id) {
        orderService.delivery(id);
        return Result.success();
    }

    @PutMapping("/complete/{id}")
    @ApiOperation("完成订单")
    @RequireRole({RoleConstant.ADMIN, RoleConstant.MERCHANT})
    public Result complete(@PathVariable("id") Long id) {
        orderService.complete(id);
        return Result.success();
    }

    @PostMapping("/assign/{id}")
    @ApiOperation("分配骑手")
    @RequireRole({RoleConstant.ADMIN, RoleConstant.MERCHANT})
    public Result assignRider(@PathVariable("id") Long id, Long riderId) {
        orderService.assignRider(id, riderId);
        return Result.success();
    }

    // ==================== 配送员接口 ====================

    @GetMapping("/rider/pool")
    @ApiOperation("待抢单订单")
    @RequireRole(RoleConstant.RIDER)
    public Result<List<Orders>> riderPool() {
        return Result.success(orderService.riderPool());
    }

    @GetMapping("/rider/mine")
    @ApiOperation("我的配送订单")
    @RequireRole(RoleConstant.RIDER)
    public Result<List<Orders>> riderMine() {
        return Result.success(orderService.riderMine());
    }

    @PostMapping("/rider/grab/{id}")
    @ApiOperation("骑手抢单")
    @RequireRole(RoleConstant.RIDER)
    public Result grab(@PathVariable("id") Long id) {
        orderService.grab(id);
        return Result.success();
    }

    @PostMapping("/rider/complete/{id}")
    @ApiOperation("骑手送达")
    @RequireRole(RoleConstant.RIDER)
    public Result riderComplete(@PathVariable("id") Long id) {
        orderService.riderComplete(id);
        return Result.success();
    }
}
