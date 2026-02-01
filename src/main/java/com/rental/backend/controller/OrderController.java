package com.rental.backend.controller;

import com.rental.backend.common.Result;
import com.rental.backend.common.UserContext;
import com.rental.backend.dto.OrderDto;
import com.rental.backend.entity.Order;
import com.rental.backend.exception.BusinessException;
import com.rental.backend.service.DisputeService;
import com.rental.backend.service.OrderService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 订单控制器
 */
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;
    private final DisputeService disputeService;

    public OrderController(OrderService orderService, DisputeService disputeService) {
        this.orderService = orderService;
        this.disputeService = disputeService;
    }

    /**
     * 创建订单
     */
    @PostMapping
    public Result<Order> create(@RequestBody OrderDto.CreateRequest request) {
        Long currentUserId = UserContext.getUserId();
        if (currentUserId == null)
            throw new BusinessException(401, "请先登录");

        // 强制覆盖请求体中的 renterId，防止帮别人下单
        request.setRenterId(currentUserId);

        return Result.success(orderService.create(request));
    }

    /**
     * 获取订单详情
     */
    @GetMapping("/{id}")
    public Result<OrderDto.OrderResponse> detail(@PathVariable Long id) {
        Long currentUserId = UserContext.getUserId();
        if (currentUserId == null) {
            throw new BusinessException(401, "请先登录");
        }
        return Result.success(orderService.getDetail(id, currentUserId));
    }

    /**
     * 支付订单
     * 注意：仍需校验订单归属，建议 service 层处理
     */
    @PostMapping("/{id}/pay")
    public Result<String> pay(@PathVariable Long id, @RequestParam(required = false) String method) {
        Long currentUserId = UserContext.getUserId();
        if (currentUserId == null)
            throw new BusinessException(401, "请先登录");

        orderService.pay(id, currentUserId, method);
        return Result.success("支付成功");
    }

    /**
     * 号主订单列表
     */
    @GetMapping("/owner")
    public Result<List<OrderDto.OwnerOrderResponse>> ownerOrders() {
        Long currentUserId = UserContext.getUserId();
        if (currentUserId == null) {
            throw new BusinessException(401, "请先登录");
        }
        return Result.success(orderService.listOwnerOrders(currentUserId));
    }

    /**
     * 完成订单
     */
    @PostMapping("/{id}/complete")
    public Result<String> complete(@PathVariable Long id) {
        Long currentUserId = UserContext.getUserId();
        if (currentUserId == null) {
            throw new BusinessException(401, "请先登录");
        }
        orderService.complete(id, currentUserId);
        return Result.success("订单已完成");
    }

    /**
     * 取消订单
     */
    @PostMapping("/{id}/cancel")
    public Result<String> cancel(@PathVariable Long id) {
        Long currentUserId = UserContext.getUserId();
        if (currentUserId == null) {
            throw new BusinessException(401, "请先登录");
        }
        orderService.cancel(id, currentUserId);
        return Result.success("订单已取消");
    }

    /**
     * 续租订单
     */
    @PostMapping("/{id}/extend")
    public Result<String> extend(@PathVariable Long id, @RequestBody OrderDto.ExtendRequest request) {
        Long currentUserId = UserContext.getUserId();
        if (currentUserId == null) {
            throw new BusinessException(401, "请先登录");
        }
        orderService.extend(id, currentUserId, request.getDurationHours());
        return Result.success("续租成功");
    }

    /**
     * 提交纠纷
     */
    @PostMapping("/{id}/dispute")
    public Result<String> dispute(@PathVariable Long id, @RequestBody OrderDto.DisputeRequest request) {
        Long currentUserId = UserContext.getUserId();
        if (currentUserId == null) {
            throw new BusinessException(401, "请先登录");
        }
        disputeService.create(id, currentUserId,
                request != null ? request.getReason() : null,
                request != null ? request.getEvidenceImgs() : null);
        return Result.success("纠纷已提交");
    }

    /**
     * 获取我的订单
     * 安全修复：移除 @RequestParam userId，改用 UserContext
     */
    @GetMapping("/my")
    public Result<List<OrderDto.OrderResponse>> my() {
        Long currentUserId = UserContext.getUserId();
        if (currentUserId == null) {
            throw new BusinessException(401, "未登录或登录已失效");
        }
        return Result.success(orderService.listMy(currentUserId));
    }

    /**
     * 获取订单账号密码（上号器）
     * 安全修复：移除 @RequestParam userId
     */
    @GetMapping("/{id}/credentials")
    public Result<OrderDto.CredentialsResponse> getCredentials(@PathVariable Long id) {
        Long currentUserId = UserContext.getUserId();
        if (currentUserId == null) {
            throw new BusinessException(401, "未登录");
        }
        return Result.success(orderService.getCredentials(id, currentUserId));
    }
}
