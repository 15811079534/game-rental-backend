package com.rental.backend.controller;

import com.rental.backend.common.Result;
import com.rental.backend.common.UserContext;
import com.rental.backend.dto.AccountDto;
import com.rental.backend.dto.UserDto;
import com.rental.backend.exception.BusinessException;
import com.rental.backend.service.FavoriteService;
import com.rental.backend.service.UserService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final FavoriteService favoriteService;
    private final UserService userService;

    public UserController(FavoriteService favoriteService, UserService userService) {
        this.favoriteService = favoriteService;
        this.userService = userService;
    }

    @GetMapping("/me/favorites")
    public Result<List<AccountDto.AccountResponse>> favorites() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(401, "请先登录");
        }
        return Result.success(favoriteService.listFavorites(userId));
    }

    @PostMapping("/me/favorites")
    public Result<String> addFavorite(@RequestBody UserDto.FavoriteRequest request) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(401, "请先登录");
        }
        favoriteService.addFavorite(userId, request.getAccountId());
        return Result.success("已收藏");
    }

    @DeleteMapping("/me/favorites/{accountId}")
    public Result<String> removeFavorite(@PathVariable Long accountId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(401, "请先登录");
        }
        favoriteService.removeFavorite(userId, accountId);
        return Result.success("已取消收藏");
    }

    @PostMapping("/password")
    public Result<String> updatePassword(@RequestBody UserDto.PasswordUpdateRequest request) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(401, "请先登录");
        }
        userService.updatePassword(userId, request);
        return Result.success("密码已更新");
    }

    @PostMapping("/bind-phone")
    public Result<String> bindPhone(@RequestBody UserDto.BindPhoneRequest request) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(401, "请先登录");
        }
        userService.bindPhone(userId, request.getPhone());
        return Result.success("手机号绑定成功");
    }
}
