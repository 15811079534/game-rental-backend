package com.rental.backend.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.rental.backend.common.Result;
import com.rental.backend.common.UserContext;
import com.rental.backend.dto.AdminDto;
import com.rental.backend.entity.Dispute;
import com.rental.backend.entity.GameAccount;
import com.rental.backend.entity.Order;
import com.rental.backend.entity.User;
import com.rental.backend.exception.BusinessException;
import com.rental.backend.service.DisputeService;
import com.rental.backend.service.GameAccountService;
import com.rental.backend.service.OrderService;
import com.rental.backend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class AdminController {

    @Autowired
    private GameAccountService accountService;

    @Autowired
    private DisputeService disputeService;

    @Autowired
    private OrderService orderService;

    @Autowired
    private UserService userService;

    // ========== 用户管理 ==========

    @GetMapping("/users")
    public Result<AdminDto.UserPageResponse> listUsers(AdminDto.UserListRequest request) {
        ensureAdmin();

        QueryWrapper<User> wrapper = new QueryWrapper<>();

        if (StringUtils.hasText(request.getKeyword())) {
            wrapper.and(w -> w
                .like("username", request.getKeyword())
                .or().like("nickname", request.getKeyword())
                .or().like("phone", request.getKeyword())
                .or().like("real_name", request.getKeyword())
            );
        }
        if (StringUtils.hasText(request.getRole())) {
            wrapper.eq("role", request.getRole());
        }
        if (StringUtils.hasText(request.getType())) {
            wrapper.eq("type", request.getType());
        }
        if (request.getIsVerified() != null) {
            wrapper.eq("is_verified", request.getIsVerified());
        }
        if (StringUtils.hasText(request.getStatus())) {
            wrapper.eq("status", request.getStatus());
        }
        wrapper.orderByDesc("created_at");

        Page<User> page = userService.page(
            new Page<>(request.getPage(), request.getSize()),
            wrapper
        );

        List<Long> userIds = page.getRecords().stream()
            .map(User::getId)
            .collect(Collectors.toList());

        Map<Long, Long> orderCounts = Map.of();
        Map<Long, Long> accountCounts = Map.of();

        if (!userIds.isEmpty()) {
            List<Order> orders = orderService.list(
                new QueryWrapper<Order>().in("renter_id", userIds)
            );
            orderCounts = orders.stream()
                .collect(Collectors.groupingBy(Order::getRenterId, Collectors.counting()));

            List<GameAccount> accounts = accountService.list(
                new QueryWrapper<GameAccount>().in("owner_id", userIds)
            );
            accountCounts = accounts.stream()
                .collect(Collectors.groupingBy(GameAccount::getOwnerId, Collectors.counting()));
        }

        Map<Long, Long> finalOrderCounts = orderCounts;
        Map<Long, Long> finalAccountCounts = accountCounts;

        List<AdminDto.UserResponse> list = page.getRecords().stream().map(user -> {
            AdminDto.UserResponse resp = new AdminDto.UserResponse();
            resp.setId(user.getId());
            resp.setUsername(user.getUsername());
            resp.setNickname(user.getNickname());
            resp.setRole(user.getRole());
            resp.setType(user.getType());
            resp.setBalance(user.getBalance());
            resp.setIsVerified(user.getIsVerified());
            resp.setRealName(maskRealName(user.getRealName()));
            resp.setPhone(maskPhone(user.getPhone()));
            resp.setStatus("ACTIVE"); // TODO: Add status column to User table
            resp.setCreatedAt(user.getCreatedAt());
            resp.setOrderCount(finalOrderCounts.getOrDefault(user.getId(), 0L).intValue());
            resp.setAccountCount(finalAccountCounts.getOrDefault(user.getId(), 0L).intValue());
            return resp;
        }).collect(Collectors.toList());

        AdminDto.UserPageResponse response = new AdminDto.UserPageResponse();
        response.setList(list);
        response.setTotal(page.getTotal());
        response.setPage(request.getPage());
        response.setSize(request.getSize());

        return Result.success(response);
    }

    @GetMapping("/users/{id}")
    public Result<AdminDto.UserResponse> getUser(@PathVariable Long id) {
        ensureAdmin();

        User user = userService.getById(id);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }

        long orderCount = orderService.count(
            new QueryWrapper<Order>().eq("renter_id", id)
        );
        long accountCount = accountService.count(
            new QueryWrapper<GameAccount>().eq("owner_id", id)
        );

        AdminDto.UserResponse resp = new AdminDto.UserResponse();
        resp.setId(user.getId());
        resp.setUsername(user.getUsername());
        resp.setNickname(user.getNickname());
        resp.setRole(user.getRole());
        resp.setType(user.getType());
        resp.setBalance(user.getBalance());
        resp.setIsVerified(user.getIsVerified());
        resp.setRealName(user.getRealName());
        resp.setPhone(user.getPhone());
        // resp.setStatus(user.getStatus() != null ? user.getStatus() : "ACTIVE"); // TODO: Add status column
        resp.setCreatedAt(user.getCreatedAt());
        resp.setOrderCount((int) orderCount);
        resp.setAccountCount((int) accountCount);

        return Result.success(resp);
    }

    @PatchMapping("/users/{id}/status")
    public Result<String> updateUserStatus(@PathVariable Long id,
            @RequestBody AdminDto.StatusUpdateRequest request) {
        ensureAdmin();

        User user = userService.getById(id);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }

        if ("ADMIN".equalsIgnoreCase(user.getRole())) {
            throw new BusinessException(403, "不能修改管理员状态");
        }

        // TODO: Add status column to database
        // user.setStatus(request.getStatus());
        user.setUpdatedAt(LocalDateTime.now());
        userService.updateById(user);

        return Result.success("状态已更新");
    }

    // ========== 统计数据 ==========

    @GetMapping("/stats")
    public Result<AdminDto.DashboardStats> getStats() {
        ensureAdmin();

        LocalDateTime todayStart = LocalDate.now().atStartOfDay();

        long todayOrders = orderService.count(
            new QueryWrapper<Order>().ge("created_at", todayStart)
        );

        List<Order> todayOrderList = orderService.list(
            new QueryWrapper<Order>()
                .ge("created_at", todayStart)
                .eq("status", "COMPLETED")
        );
        BigDecimal todayRevenue = todayOrderList.stream()
            .map(o -> o.getAmount() != null ? o.getAmount() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        long newUsers = userService.count(
            new QueryWrapper<User>().ge("created_at", todayStart)
        );

        long activeAccounts = accountService.count(
            new QueryWrapper<GameAccount>().eq("status", "RENTING")
        );

        long pendingAudit = accountService.count(
            new QueryWrapper<GameAccount>().eq("status", "AUDITING")
        );

        long pendingDispute = disputeService.count(
            new QueryWrapper<Dispute>().eq("status", "PENDING")
        );

        long pendingVerify = userService.count(
            new QueryWrapper<User>()
                .isNotNull("real_name")
                .eq("is_verified", false)
        );

        AdminDto.DashboardStats stats = new AdminDto.DashboardStats();
        stats.setTodayOrders(todayOrders);
        stats.setTodayRevenue(todayRevenue);
        stats.setNewUsers(newUsers);
        stats.setActiveAccounts(activeAccounts);
        stats.setPendingAudit(pendingAudit);
        stats.setPendingWithdraw(0L);
        stats.setPendingDispute(pendingDispute);
        stats.setPendingVerify(pendingVerify);

        return Result.success(stats);
    }

    // ========== 账号管理 ==========

    @GetMapping("/accounts")
    public Result<AdminDto.AccountPageResponse> listAccounts(AdminDto.AccountListRequest request) {
        ensureAdmin();

        QueryWrapper<GameAccount> wrapper = new QueryWrapper<>();

        if (StringUtils.hasText(request.getKeyword())) {
            wrapper.and(w -> w
                .like("title", request.getKeyword())
                .or().like("description", request.getKeyword())
            );
        }
        if (StringUtils.hasText(request.getGameName())) {
            wrapper.eq("game_name", request.getGameName());
        }
        if (StringUtils.hasText(request.getStatus())) {
            wrapper.eq("status", request.getStatus());
        }
        wrapper.orderByDesc("created_at");

        Page<GameAccount> page = accountService.page(
            new Page<>(request.getPage(), request.getSize()),
            wrapper
        );

        List<Long> ownerIds = page.getRecords().stream()
            .map(GameAccount::getOwnerId)
            .distinct()
            .collect(Collectors.toList());

        Map<Long, User> ownerMap = Map.of();
        if (!ownerIds.isEmpty()) {
            List<User> owners = userService.list(
                new QueryWrapper<User>().in("id", ownerIds)
            );
            ownerMap = owners.stream()
                .collect(Collectors.toMap(User::getId, u -> u));
        }

        Map<Long, User> finalOwnerMap = ownerMap;
        List<AdminDto.AccountResponse> list = page.getRecords().stream().map(account -> {
            User owner = finalOwnerMap.get(account.getOwnerId());
            AdminDto.AccountResponse resp = new AdminDto.AccountResponse();
            resp.setId(account.getId());
            resp.setTitle(account.getTitle());
            resp.setGameName(account.getGameName());
            resp.setLevel(account.getLevel());
            resp.setHourlyPrice(account.getHourlyPrice());
            resp.setDeposit(account.getDeposit());
            resp.setStatus(account.getStatus());
            resp.setRating(account.getRating());
            resp.setRentCount(account.getRentCount());
            resp.setOwnerId(account.getOwnerId());
            resp.setOwnerName(owner != null ? owner.getNickname() : "未知");
            resp.setImages(account.getImages());
            resp.setTags(account.getTags());
            resp.setCreatedAt(account.getCreatedAt());
            return resp;
        }).collect(Collectors.toList());

        AdminDto.AccountPageResponse response = new AdminDto.AccountPageResponse();
        response.setList(list);
        response.setTotal(page.getTotal());
        response.setPage(request.getPage());
        response.setSize(request.getSize());

        return Result.success(response);
    }

    @GetMapping("/accounts/{id}")
    public Result<AdminDto.AccountResponse> getAccount(@PathVariable Long id) {
        ensureAdmin();

        GameAccount account = accountService.getById(id);
        if (account == null) {
            throw new BusinessException(404, "账号不存在");
        }

        User owner = userService.getById(account.getOwnerId());

        AdminDto.AccountResponse resp = new AdminDto.AccountResponse();
        resp.setId(account.getId());
        resp.setTitle(account.getTitle());
        resp.setGameName(account.getGameName());
        resp.setLevel(account.getLevel());
        resp.setHourlyPrice(account.getHourlyPrice());
        resp.setDeposit(account.getDeposit());
        resp.setStatus(account.getStatus());
        resp.setRating(account.getRating());
        resp.setRentCount(account.getRentCount());
        resp.setOwnerId(account.getOwnerId());
        resp.setOwnerName(owner != null ? owner.getNickname() : "未知");
        resp.setImages(account.getImages());
        resp.setTags(account.getTags());
        resp.setCreatedAt(account.getCreatedAt());

        return Result.success(resp);
    }

    @PatchMapping("/accounts/{id}/status")
    public Result<String> updateAccountStatus(@PathVariable Long id,
            @RequestBody AdminDto.StatusUpdateRequest request) {
        ensureAdmin();

        GameAccount account = accountService.getById(id);
        if (account == null) {
            throw new BusinessException(404, "账号不存在");
        }

        account.setStatus(request.getStatus());
        account.setUpdatedAt(LocalDateTime.now());
        accountService.updateById(account);

        return Result.success("状态已更新");
    }

    // ========== 订单管理 ==========

    @GetMapping("/orders")
    public Result<AdminDto.OrderPageResponse> listOrders(AdminDto.OrderListRequest request) {
        ensureAdmin();

        QueryWrapper<Order> wrapper = new QueryWrapper<>();

        if (StringUtils.hasText(request.getKeyword())) {
            wrapper.like("order_no", request.getKeyword());
        }
        if (StringUtils.hasText(request.getStatus())) {
            wrapper.eq("status", request.getStatus());
        }
        wrapper.orderByDesc("created_at");

        Page<Order> page = orderService.page(
            new Page<>(request.getPage(), request.getSize()),
            wrapper
        );

        List<Long> renterIds = page.getRecords().stream()
            .map(Order::getRenterId)
            .distinct()
            .collect(Collectors.toList());

        List<Long> accountIds = page.getRecords().stream()
            .map(Order::getAccountId)
            .distinct()
            .collect(Collectors.toList());

        List<Long> orderIds = page.getRecords().stream()
            .map(Order::getId)
            .collect(Collectors.toList());

        Map<Long, User> renterMap = Map.of();
        Map<Long, GameAccount> accountMap = Map.of();
        Map<Long, Boolean> disputeMap = Map.of();

        if (!renterIds.isEmpty()) {
            List<User> renters = userService.list(
                new QueryWrapper<User>().in("id", renterIds)
            );
            renterMap = renters.stream()
                .collect(Collectors.toMap(User::getId, u -> u));
        }

        if (!accountIds.isEmpty()) {
            List<GameAccount> accounts = accountService.list(
                new QueryWrapper<GameAccount>().in("id", accountIds)
            );
            accountMap = accounts.stream()
                .collect(Collectors.toMap(GameAccount::getId, a -> a));
        }

        if (!orderIds.isEmpty()) {
            List<Dispute> disputes = disputeService.list(
                new QueryWrapper<Dispute>().in("order_id", orderIds)
            );
            disputeMap = disputes.stream()
                .collect(Collectors.toMap(Dispute::getOrderId, d -> true, (a, b) -> a));
        }

        Map<Long, User> finalRenterMap = renterMap;
        Map<Long, GameAccount> finalAccountMap = accountMap;
        Map<Long, Boolean> finalDisputeMap = disputeMap;

        List<AdminDto.OrderResponse> list = page.getRecords().stream().map(order -> {
            User renter = finalRenterMap.get(order.getRenterId());
            GameAccount account = finalAccountMap.get(order.getAccountId());

            AdminDto.OrderResponse resp = new AdminDto.OrderResponse();
            resp.setId(order.getId());
            resp.setOrderNo(order.getOrderNo());
            resp.setRenterId(order.getRenterId());
            resp.setRenterName(renter != null ? renter.getNickname() : "未知");
            resp.setAccountId(order.getAccountId());
            resp.setAccountTitle(account != null ? account.getTitle() : "未知");
            resp.setGameName(account != null ? account.getGameName() : "未知");
            resp.setStatus(order.getStatus());
            resp.setAmount(order.getAmount());
            resp.setDeposit(order.getDeposit());
            resp.setStartTime(order.getStartTime());
            resp.setEndTime(order.getEndTime());
            resp.setCreatedAt(order.getCreatedAt());
            resp.setHasDispute(finalDisputeMap.getOrDefault(order.getId(), false));
            return resp;
        }).collect(Collectors.toList());

        AdminDto.OrderPageResponse response = new AdminDto.OrderPageResponse();
        response.setList(list);
        response.setTotal(page.getTotal());
        response.setPage(request.getPage());
        response.setSize(request.getSize());

        return Result.success(response);
    }

    @GetMapping("/orders/{id}")
    public Result<AdminDto.OrderResponse> getOrder(@PathVariable Long id) {
        ensureAdmin();

        Order order = orderService.getById(id);
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }

        User renter = userService.getById(order.getRenterId());
        GameAccount account = accountService.getById(order.getAccountId());
        boolean hasDispute = disputeService.count(
            new QueryWrapper<Dispute>().eq("order_id", id)
        ) > 0;

        AdminDto.OrderResponse resp = new AdminDto.OrderResponse();
        resp.setId(order.getId());
        resp.setOrderNo(order.getOrderNo());
        resp.setRenterId(order.getRenterId());
        resp.setRenterName(renter != null ? renter.getNickname() : "未知");
        resp.setAccountId(order.getAccountId());
        resp.setAccountTitle(account != null ? account.getTitle() : "未知");
        resp.setGameName(account != null ? account.getGameName() : "未知");
        resp.setStatus(order.getStatus());
        resp.setAmount(order.getAmount());
        resp.setDeposit(order.getDeposit());
        resp.setStartTime(order.getStartTime());
        resp.setEndTime(order.getEndTime());
        resp.setCreatedAt(order.getCreatedAt());
        resp.setHasDispute(hasDispute);

        return Result.success(resp);
    }

    @GetMapping("/audit/accounts")
    public Result<List<AdminDto.AuditAccountResponse>> auditQueue() {
        ensureAdmin();
        List<GameAccount> accounts = accountService.list(new QueryWrapper<GameAccount>()
                .eq("status", "AUDITING")
                .orderByDesc("created_at"));
        List<AdminDto.AuditAccountResponse> responses = accounts.stream().map(account -> {
            AdminDto.AuditAccountResponse resp = new AdminDto.AuditAccountResponse();
            resp.setId(account.getId());
            resp.setTitle(account.getTitle());
            resp.setGameName(account.getGameName());
            resp.setHourlyPrice(account.getHourlyPrice());
            resp.setStatus(account.getStatus());
            resp.setOwnerId(account.getOwnerId());
            return resp;
        }).collect(Collectors.toList());
        return Result.success(responses);
    }

    @GetMapping("/disputes")
    public Result<List<AdminDto.DisputeResponse>> disputeQueue() {
        ensureAdmin();
        List<Dispute> disputes = disputeService.list(new QueryWrapper<Dispute>()
                .orderByDesc("created_at"));
        if (disputes.isEmpty()) {
            return Result.success(List.of());
        }

        List<Long> orderIds = disputes.stream()
                .map(Dispute::getOrderId)
                .distinct()
                .collect(Collectors.toList());
        List<Order> orders = orderService.list(new QueryWrapper<Order>().in("id", orderIds));
        Map<Long, Order> orderMap = orders.stream().collect(Collectors.toMap(Order::getId, order -> order));

        List<Long> renterIds = orders.stream()
                .map(Order::getRenterId)
                .distinct()
                .collect(Collectors.toList());
        List<User> renters = renterIds.isEmpty()
                ? List.of()
                : userService.list(new QueryWrapper<User>().in("id", renterIds));
        Map<Long, User> renterMap = renters.stream().collect(Collectors.toMap(User::getId, user -> user));

        List<AdminDto.DisputeResponse> responses = disputes.stream().map(dispute -> {
            Order order = orderMap.get(dispute.getOrderId());
            User renter = order != null ? renterMap.get(order.getRenterId()) : null;
            AdminDto.DisputeResponse resp = new AdminDto.DisputeResponse();
            resp.setId(dispute.getId());
            resp.setOrderNo(order != null ? order.getOrderNo() : "UNKNOWN");
            resp.setRenter(renter != null ? renter.getNickname() : "未知用户");
            resp.setReason(dispute.getReason());
            resp.setStatus(dispute.getStatus());
            BigDecimal amount = BigDecimal.ZERO;
            if (order != null) {
                amount = amount.add(order.getAmount() != null ? order.getAmount() : BigDecimal.ZERO)
                        .add(order.getDeposit() != null ? order.getDeposit() : BigDecimal.ZERO);
            }
            resp.setAmount(amount);
            return resp;
        }).collect(Collectors.toList());
        return Result.success(responses);
    }

    @PostMapping("/audit/accounts/{id}")
    public Result<String> auditAccount(@PathVariable Long id, @RequestParam boolean pass,
            @RequestParam(required = false) String reason) {
        ensureAdmin();
        accountService.audit(id, pass, reason);
        return Result.success("Audit completed");
    }

    @PostMapping("/disputes/{id}/resolve")
    public Result<String> resolveDispute(@PathVariable Long id, @RequestParam String resolution,
            @RequestParam boolean refund) {
        ensureAdmin();
        disputeService.resolve(id, resolution, refund);
        return Result.success("Dispute resolved");
    }

    private void ensureAdmin() {
        String role = UserContext.getRole();
        if (role == null || !"ADMIN".equalsIgnoreCase(role)) {
            throw new BusinessException(403, "无权限访问");
        }
    }

    private String maskRealName(String realName) {
        if (realName == null || realName.length() < 2) {
            return realName;
        }
        return realName.charAt(0) + "*".repeat(realName.length() - 1);
    }

    private String maskPhone(String phone) {
        if (phone == null || phone.length() < 7) {
            return phone;
        }
        return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
    }
}
