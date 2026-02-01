package com.rental.backend.task;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.rental.backend.entity.Order;
import com.rental.backend.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@Slf4j
public class OrderTask {

    @Autowired
    private OrderService orderService;

    /**
     * 每分钟检查一次超时未支付订单
     * 超过 5 分钟未支付自动取消
     */
    @Scheduled(cron = "0 * * * * ?")
    public void cancelTimeoutOrders() {
        LocalDateTime timeoutThreshold = LocalDateTime.now().minusMinutes(5);

        List<Order> timeoutOrders = orderService.list(new QueryWrapper<Order>()
                .eq("status", "PENDING")
                .lt("created_at", timeoutThreshold));

        if (timeoutOrders.isEmpty()) {
            return;
        }

        log.info("开始处理超时订单，数量: {}", timeoutOrders.size());

        for (Order order : timeoutOrders) {
            try {
                orderService.cancel(order.getId(), order.getRenterId());
                log.info("自动取消超时订单: {}", order.getOrderNo());
            } catch (Exception e) {
                log.error("自动取消订单失败: " + order.getOrderNo(), e);
            }
        }
    }
}
