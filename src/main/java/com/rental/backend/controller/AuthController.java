package com.rental.backend.controller;

import com.rental.backend.common.Result;
import com.rental.backend.common.UserContext;
import com.rental.backend.dto.AuthDto;
import com.rental.backend.entity.User;
import com.rental.backend.exception.BusinessException;
import com.rental.backend.service.UserService;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result<AuthDto.LoginResponse> login(@RequestBody AuthDto.LoginRequest request) {
        return Result.success(userService.login(request));
    }

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Result<AuthDto.RegisterResponse> register(@RequestBody AuthDto.RegisterRequest request) {
        User user = userService.register(request);
        return Result.success(new AuthDto.RegisterResponse(user.getId(), user.getUsername(), user.getNickname(),
                user.getRole()));
    }

    /**
     * 实名认证
     */
    @PostMapping("/verify")
    public Result<String> verify(@RequestBody AuthDto.VerifyRequest request) {
        Long currentUserId = UserContext.getUserId();
        if (currentUserId == null) {
            throw new BusinessException(401, "请先登录");
        }
        request.setUserId(currentUserId);
        userService.verify(request);
        return Result.success("认证成功");
    }
}
