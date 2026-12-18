package com.campus.task;

import com.campus.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 订单相关定时任务
 */
@Component
@Slf4j
public class OrderTask {

    @Autowired
    private OrderService orderService;

    /**
     * 每分钟处理一次超时未支付订单（15分钟），自动取消并恢复库存/优惠券
     */
    @Scheduled(cron = "0 * * * * ?")
    public void processTimeoutOrder() {
        try {
            orderService.cancelTimeout();
        } catch (Exception e) {
            log.error("处理超时订单失败", e);
        }
    }
}
