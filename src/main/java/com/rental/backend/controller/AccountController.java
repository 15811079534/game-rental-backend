package com.rental.backend.controller;

import com.rental.backend.common.Result;
import com.rental.backend.common.UserContext;
import com.rental.backend.dto.AccountDto;
import com.rental.backend.exception.BusinessException;
import com.rental.backend.service.AccountReportService;
import com.rental.backend.service.GameAccountService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 游戏账号控制器
 */
@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final GameAccountService accountService;
    private final AccountReportService reportService;

    public AccountController(GameAccountService accountService, AccountReportService reportService) {
        this.accountService = accountService;
        this.reportService = reportService;
    }

    /**
     * 发布账号
     */
    @PostMapping
    public Result<Long> publish(@RequestBody AccountDto.PublishRequest request) {
        Long userId = UserContext.getUserId();
        if (userId == null)
            throw new BusinessException(401, "请先登录");

        request.setOwnerId(userId); // 强制绑定当前用户
        return Result.success(accountService.publish(request));
    }

    /**
     * 搜索账号
     */
    @PostMapping("/search")
    public Result<List<AccountDto.AccountResponse>> search(@RequestBody AccountDto.SearchRequest request) {
        return Result.success(accountService.search(request));
    }

    /**
     * 获取可租账号列表
     */
    @GetMapping
    public Result<List<AccountDto.AccountResponse>> list() {
        return Result.success(accountService.listActive());
    }

    /**
     * 获取账号详情
     */
    @GetMapping("/{id}")
    public Result<AccountDto.AccountResponse> detail(@PathVariable Long id) {
        return Result.success(accountService.getDetail(id));
    }

    /**
     * 获取我的账号（号主）
     */
    @GetMapping("/my")
    public Result<List<AccountDto.AccountResponse>> my() {
        Long userId = UserContext.getUserId();
        if (userId == null)
            throw new BusinessException(401, "请先登录");

        return Result.success(accountService.listMy(userId));
    }

    /**
     * 更新账号信息（号主）
     */
    @PutMapping("/{id}")
    public Result<String> update(@PathVariable Long id, @RequestBody AccountDto.UpdateRequest request) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(401, "请先登录");
        }
        accountService.updateAccount(id, userId, request);
        return Result.success("更新成功");
    }

    /**
     * 下架账号（号主）
     */
    @PostMapping("/{id}/offline")
    public Result<String> offline(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(401, "请先登录");
        }
        accountService.offline(id, userId);
        return Result.success("已下架");
    }

    /**
     * 举报账号
     */
    @PostMapping("/{id}/report")
    public Result<String> report(@PathVariable Long id, @RequestBody(required = false) AccountDto.ReportRequest request) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(401, "请先登录");
        }

        String reason = request != null ? request.getReason() : null;
        reportService.report(userId, id, reason);
        return Result.success("举报已提交");
    }
}
