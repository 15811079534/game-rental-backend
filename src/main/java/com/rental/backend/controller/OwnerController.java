package com.rental.backend.controller;

import com.rental.backend.common.Result;
import com.rental.backend.common.UserContext;
import com.rental.backend.dto.OwnerDto;
import com.rental.backend.exception.BusinessException;
import com.rental.backend.service.OrderService;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/owner/earnings")
public class OwnerController {

    private final OrderService orderService;

    public OwnerController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/summary")
    public Result<OwnerDto.EarningsSummary> summary() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(401, "请先登录");
        }
        return Result.success(orderService.getOwnerSummary(userId));
    }

    @GetMapping("/trend")
    public Result<List<BigDecimal>> trend(@RequestParam(defaultValue = "week") String range) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(401, "请先登录");
        }
        return Result.success(orderService.getOwnerTrend(userId, range));
    }
}
