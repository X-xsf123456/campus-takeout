package com.campus.controller.user;

import com.campus.context.BaseContext;
import com.campus.dto.OrdersPaymentDTO;
import com.campus.dto.OrdersSubmitDTO;
import com.campus.entity.OrderTracking;
import com.campus.result.PageResult;
import com.campus.result.Result;
import com.campus.service.OrderService;
import com.campus.vo.OrderPaymentVO;
import com.campus.vo.OrderSubmitVO;
import com.campus.vo.OrderVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController("userOrderController")
@RequestMapping("/user/order")
@Api(tags = "用户端订单相关接口")
@Slf4j
public class OrderController {

    @Autowired
    private OrderService orderService;

    @PostMapping("/submit")
    @ApiOperation("用户下单")
    public Result<OrderSubmitVO> submit(@RequestBody OrdersSubmitDTO ordersSubmitDTO) {
        return Result.success(orderService.submitOrder(ordersSubmitDTO));
    }

    @PutMapping("/payment")
    @ApiOperation("订单支付（模拟）")
    public Result<OrderPaymentVO> payment(@RequestBody OrdersPaymentDTO ordersPaymentDTO) throws Exception {
        return Result.success(orderService.payment(ordersPaymentDTO));
    }

    @GetMapping("/historyOrders")
    @ApiOperation("历史订单查询")
    public Result<PageResult> page(int page, int pageSize, Integer status) {
        return Result.success(orderService.pageQuery4User(page, pageSize, status));
    }

    @DeleteMapping("/delete/{id}")
    @ApiOperation("用户删除订单")
    public Result delete(@PathVariable Long id) {
        orderService.userDeleteOrder(id);
        return Result.success();
    }

    @GetMapping("/statusCounts")
    @ApiOperation("用户端各状态订单数量")
    public Result<Map<String, Integer>> statusCounts() {
        return Result.success(orderService.countByUserStatus(BaseContext.getCurrentId()));
    }

    @GetMapping("/orderDetail/{id}")
    @ApiOperation("查询订单详情")
    public Result<OrderVO> details(@PathVariable("id") Long id) {
        return Result.success(orderService.details(id));
    }

    @GetMapping("/tracking/{id}")
    @ApiOperation("订单状态跟踪")
    public Result<List<OrderTracking>> tracking(@PathVariable("id") Long id) {
        return Result.success(orderService.details(id).getTrackingList());
    }

    @PutMapping("/cancel/{id}")
    @ApiOperation("取消订单")
    public Result cancel(@PathVariable("id") Long id) throws Exception {
        orderService.userCancelById(id);
        return Result.success();
    }

    @PostMapping("/repetition/{id}")
    @ApiOperation("再来一单")
    public Result repetition(@PathVariable Long id) {
        orderService.repetition(id);
        return Result.success();
    }

    @GetMapping("/reminder/{id}")
    @ApiOperation("客户催单")
    public Result reminder(@PathVariable("id") Long id) {
        orderService.reminder(id);
        return Result.success();
    }
}
