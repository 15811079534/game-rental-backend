package com.rental.backend.controller;

import com.rental.backend.common.Result;
import com.rental.backend.common.UserContext;
import com.rental.backend.entity.User;
import com.rental.backend.exception.BusinessException;
import com.rental.backend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/wallet")
public class WalletController {

    @Autowired
    private UserService userService;

    @GetMapping("/balance")
    public Result<BigDecimal> getBalance() {
        Long currentUserId = UserContext.getUserId();
        if (currentUserId == null) {
            throw new BusinessException(401, "请先登录");
        }
        User user = userService.getById(currentUserId);
        if (user == null)
            return Result.error("User not found");
        return Result.success(user.getBalance());
    }

    @PostMapping("/withdraw")
    public Result<String> withdraw(@RequestParam BigDecimal amount) {
        Long currentUserId = UserContext.getUserId();
        if (currentUserId == null) {
            throw new BusinessException(401, "请先登录");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return Result.error("Invalid amount");
        }
        User user = userService.getById(currentUserId);
        if (user == null)
            return Result.error("User not found");

        if (user.getBalance().compareTo(amount) < 0) {
            return Result.error("Insufficient balance");
        }

        // Deduct balance
        user.setBalance(user.getBalance().subtract(amount));
        userService.updateById(user);

        // Log transaction (omitted for simple demo)

        return Result.success("Withdrawal application submitted");
    }

    @PostMapping("/recharge")
    public Result<String> recharge(@RequestParam BigDecimal amount) {
        Long currentUserId = UserContext.getUserId();
        if (currentUserId == null) {
            throw new BusinessException(401, "请先登录");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return Result.error("Invalid amount");
        }
        User user = userService.getById(currentUserId);
        if (user == null) {
            return Result.error("User not found");
        }
        user.setBalance(user.getBalance().add(amount));
        userService.updateById(user);
        return Result.success("充值成功");
    }
}
