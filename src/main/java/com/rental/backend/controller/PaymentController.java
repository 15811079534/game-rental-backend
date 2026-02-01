package com.rental.backend.controller;

import com.rental.backend.common.Result;
import com.rental.backend.common.UserContext;
import com.rental.backend.dto.PaymentDto;
import com.rental.backend.entity.Order;
import com.rental.backend.exception.BusinessException;
import com.rental.backend.service.AlipayService;
import com.rental.backend.service.OrderService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/payment")
@Slf4j
@CrossOrigin(origins = "*")
public class PaymentController {

    @Autowired
    private AlipayService alipayService;

    @Autowired
    private OrderService orderService;

    @PostMapping("/pc")
    public Result<String> createPcPayment(@RequestBody PaymentDto.PayRequest request) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(401, "请先登录");
        }

        Order order = orderService.getById(request.getOrderId());
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }

        if (!order.getRenterId().equals(userId)) {
            throw new BusinessException(403, "无权操作此订单");
        }

        if (!"PENDING".equals(order.getStatus())) {
            throw new BusinessException(400, "订单状态无需支付");
        }

        String form = alipayService.createPcPayment(order);
        return Result.success(form);
    }

    @PostMapping("/wap")
    public Result<String> createWapPayment(@RequestBody PaymentDto.PayRequest request) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(401, "请先登录");
        }

        Order order = orderService.getById(request.getOrderId());
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }

        if (!order.getRenterId().equals(userId)) {
            throw new BusinessException(403, "无权操作此订单");
        }

        if (!"PENDING".equals(order.getStatus())) {
            throw new BusinessException(400, "订单状态无需支付");
        }

        String form = alipayService.createWapPayment(order);
        return Result.success(form);
    }

    @PostMapping("/notify")
    public String notify(HttpServletRequest request) {
        log.info("收到支付宝异步通知");
        Map<String, String> params = new HashMap<>();
        Map<String, String[]> requestParams = request.getParameterMap();
        for (String name : requestParams.keySet()) {
            String[] values = requestParams.get(name);
            String valueStr = "";
            for (int i = 0; i < values.length; i++) {
                valueStr = (i == values.length - 1) ? valueStr + values[i] : valueStr + values[i] + ",";
            }
            params.put(name, valueStr);
        }

        // 1. 验签
        boolean signVerified = alipayService.verifySignature(params);
        if (!signVerified) {
            log.error("支付宝回调验签失败");
            return "fail";
        }

        // 2. 获取业务参数
        String orderNo = params.get("out_trade_no");
        String tradeNo = params.get("trade_no");
        String tradeStatus = params.get("trade_status");
        String totalAmount = params.get("total_amount");
        String appId = params.get("app_id");

        // 3. 校验 AppID
        if (!alipayService.getAppId().equals(appId)) {
            log.error("AppID不匹配: received={}, expected={}", appId, alipayService.getAppId());
            return "fail";
        }

        // 4. 查询订单
        Order order = orderService.getByOrderNo(orderNo);
        if (order == null) {
            log.error("订单不存在: orderNo={}", orderNo);
            return "fail";
        }

        // 5. 校验金额
        BigDecimal payAmount = new BigDecimal(totalAmount);
        BigDecimal orderAmount = order.getAmount().add(order.getDeposit());
        if (payAmount.compareTo(orderAmount) != 0) {
            log.error("金额不匹配: orderNo={}, pay={}, order={}", orderNo, payAmount, orderAmount);
            return "fail";
        }

        // 6. 处理状态
        if ("TRADE_SUCCESS".equals(tradeStatus) || "TRADE_FINISHED".equals(tradeStatus)) {
            // 幂等性检查
            if ("PENDING".equals(order.getStatus())) {
                try {
                    // 调用 Service 更新状态
                    orderService.pay(order.getId(), order.getRenterId(), "ALIPAY");
                    log.info("订单支付成功: orderNo={}, tradeNo={}", orderNo, tradeNo);
                } catch (Exception e) {
                    log.error("订单状态更新失败", e);
                    return "fail";
                }
            } else {
                log.info("订单状态已更新，忽略重复通知: orderNo={}", orderNo);
            }
        }

        return "success";
    }
}
