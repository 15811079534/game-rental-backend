package com.rental.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rental.backend.dto.OrderDto;
import com.rental.backend.dto.OwnerDto;
import com.rental.backend.entity.GameAccount;
import com.rental.backend.entity.Order;
import com.rental.backend.entity.User;
import com.rental.backend.exception.BusinessException;
import com.rental.backend.mapper.OrderMapper;
import com.rental.backend.service.GameAccountService;
import com.rental.backend.service.OrderService;
import com.rental.backend.service.UserService;
import com.rental.backend.utils.CredentialCipher;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 订单服务实现
 */
@Service
@Primary
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderServiceImpl.class);
    private final GameAccountService accountService;
    private final UserService userService;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final CredentialCipher credentialCipher;

    @Autowired
    private RedissonClient redissonClient;

    public OrderServiceImpl(GameAccountService accountService, UserService userService,
            CredentialCipher credentialCipher) {
        this.accountService = accountService;
        this.userService = userService;
        this.credentialCipher = credentialCipher;
    }

    @Override
    @Transactional
    public Order create(OrderDto.CreateRequest request) {
        String lockKey = "lock:account:" + request.getAccountId();
        RLock lock = redissonClient.getLock(lockKey);

        try {
            // 尝试获取锁，等待3秒，锁定10秒
            boolean isLocked = lock.tryLock(3, 10, TimeUnit.SECONDS);
            if (!isLocked) {
                throw new BusinessException(429, "当前下单人数过多，请稍后重试");
            }

            GameAccount account = accountService.getById(request.getAccountId());
            if (account == null || !"ACTIVE".equals(account.getStatus())) {
                throw new BusinessException("账号不可租用");
            }

            Order order = new Order();
            order.setOrderNo(UUID.randomUUID().toString().replace("-", "").substring(0, 16));
            order.setRenterId(request.getRenterId());
            order.setAccountId(request.getAccountId());
            order.setStatus("PENDING");

            BigDecimal rent = account.getHourlyPrice().multiply(BigDecimal.valueOf(request.getDurationHours()));
            order.setAmount(rent);
            order.setDeposit(account.getDeposit());

            order.setCreatedAt(LocalDateTime.now());
            order.setUpdatedAt(LocalDateTime.now());

            this.save(order);
            log.info("创建订单成功: orderNo={}", order.getOrderNo());
            return order;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new BusinessException(500, "系统繁忙");
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    @Override
    @Transactional
    public void pay(Long orderId, Long userId, String method) {
        Order order = this.getById(orderId);
        if (order == null)
            throw new BusinessException(404, "订单不存在");

        if (!order.getRenterId().equals(userId)) {
            throw new BusinessException(403, "无权操作此订单");
        }

        if (!"PENDING".equals(order.getStatus())) {
            throw new BusinessException("订单状态无需支付");
        }

        if ("balance".equalsIgnoreCase(method)) {
            BigDecimal totalAmount = nullSafe(order.getAmount()).add(nullSafe(order.getDeposit()));
            User user = userService.getById(userId);
            if (user == null) {
                throw new BusinessException(404, "用户不存在");
            }
            BigDecimal balance = user.getBalance() == null ? BigDecimal.ZERO : user.getBalance();
            if (balance.compareTo(totalAmount) < 0) {
                throw new BusinessException(400, "余额不足");
            }
            user.setBalance(balance.subtract(totalAmount));
            userService.updateById(user);

            // 余额支付直接完成
            order.setStatus("PAID");
            order.setPaymentMethod("BALANCE");
            order.setStartTime(LocalDateTime.now());
            order.setUpdatedAt(LocalDateTime.now());
            this.updateById(order);

            // 修改账号状态为出租中
            GameAccount account = accountService.getById(order.getAccountId());
            if (account == null || !"ACTIVE".equals(account.getStatus())) {
                throw new BusinessException(400, "账号已被租用");
            }

            boolean updated = accountService.update(new UpdateWrapper<GameAccount>()
                    .eq("id", account.getId())
                    .eq("status", "ACTIVE")
                    .set("status", "RENTED"));
            if (!updated) {
                throw new BusinessException(400, "账号已被租用");
            }

            log.info("余额支付成功: orderNo={}", order.getOrderNo());
        } else {
            throw new BusinessException(400, "请使用对应的支付接口发起支付");
        }
    }

    @Override
    @Transactional
    public void cancel(Long orderId, Long userId) {
        Order order = this.getById(orderId);
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }
        if (!order.getRenterId().equals(userId)) {
            throw new BusinessException(403, "无权操作此订单");
        }
        if (!"PENDING".equals(order.getStatus())) {
            throw new BusinessException(400, "当前订单不可取消");
        }
        order.setStatus("CANCELLED");
        order.setUpdatedAt(LocalDateTime.now());
        this.updateById(order);
        log.info("订单已取消: orderNo={}", order.getOrderNo());
    }

    @Override
    @Transactional
    public void complete(Long orderId, Long userId) {
        Order order = this.getById(orderId);
        if (order == null)
            throw new BusinessException(404, "订单不存在");

        if (!order.getRenterId().equals(userId)) {
            throw new BusinessException(403, "无权操作此订单");
        }

        if (!"PAID".equals(order.getStatus()) && !"RENTING".equals(order.getStatus())) {
            throw new BusinessException(400, "订单状态不可完成");
        }

        order.setStatus("COMPLETED");
        order.setEndTime(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        this.updateById(order);

        // 释放账号
        GameAccount account = accountService.getById(order.getAccountId());
        account.setStatus("ACTIVE");
        accountService.updateById(account);

        log.info("订单完成: orderNo={}", order.getOrderNo());
    }

    @Override
    @Transactional
    public void extend(Long orderId, Long userId, Integer durationHours) {
        if (durationHours == null || durationHours <= 0) {
            throw new BusinessException(400, "续租时长必须大于0");
        }

        Order order = this.getById(orderId);
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }
        if (!order.getRenterId().equals(userId)) {
            throw new BusinessException(403, "无权操作此订单");
        }
        if (!"PAID".equals(order.getStatus()) && !"RENTING".equals(order.getStatus())) {
            throw new BusinessException(400, "订单状态不可续租");
        }

        GameAccount account = accountService.getById(order.getAccountId());
        if (account == null) {
            throw new BusinessException(404, "账号不存在");
        }

        BigDecimal extraAmount = account.getHourlyPrice()
                .multiply(BigDecimal.valueOf(durationHours));
        order.setAmount(nullSafe(order.getAmount()).add(extraAmount));
        order.setStatus("RENTING");

        LocalDateTime baseTime = order.getEndTime();
        if (baseTime == null || baseTime.isBefore(LocalDateTime.now())) {
            baseTime = LocalDateTime.now();
        }
        order.setEndTime(baseTime.plusHours(durationHours));
        if (order.getStartTime() == null) {
            order.setStartTime(LocalDateTime.now());
        }
        order.setUpdatedAt(LocalDateTime.now());
        this.updateById(order);
        log.info("订单续租成功: orderNo={}, hours={}", order.getOrderNo(), durationHours);
    }

    @Override
    public List<OrderDto.OrderResponse> listMy(Long userId) {
        List<Order> orders = this.list(new QueryWrapper<Order>()
                .eq("renter_id", userId)
                .orderByDesc("created_at"));

        return orders.stream()
                .map(order -> toOrderResponse(order, accountService.getById(order.getAccountId())))
                .collect(Collectors.toList());
    }

    @Override
    public OrderDto.OrderResponse getDetail(Long orderId, Long userId) {
        Order order = this.getById(orderId);
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }

        GameAccount account = accountService.getById(order.getAccountId());
        if (account == null) {
            throw new BusinessException(404, "账号不存在");
        }

        boolean isRenter = order.getRenterId().equals(userId);
        boolean isOwner = account.getOwnerId().equals(userId);
        if (!isRenter && !isOwner) {
            throw new BusinessException(403, "无权查看此订单");
        }

        return toOrderResponse(order, account);
    }

    @Override
    public List<OrderDto.OwnerOrderResponse> listOwnerOrders(Long ownerId) {
        List<GameAccount> accounts = accountService.list(new QueryWrapper<GameAccount>()
                .eq("owner_id", ownerId));
        if (accounts.isEmpty()) {
            return Collections.emptyList();
        }

        List<Long> accountIds = accounts.stream()
                .map(GameAccount::getId)
                .collect(Collectors.toList());

        Map<Long, GameAccount> accountMap = accounts.stream()
                .collect(Collectors.toMap(GameAccount::getId, account -> account));

        List<Order> orders = this.list(new QueryWrapper<Order>()
                .in("account_id", accountIds)
                .orderByDesc("created_at"));

        return orders.stream().map(order -> {
            GameAccount account = accountMap.get(order.getAccountId());
            OrderDto.OwnerOrderResponse resp = new OrderDto.OwnerOrderResponse();
            resp.setId(order.getOrderNo());
            resp.setTitle(account != null ? account.getTitle() : "账号已删除");
            resp.setStatus(mapOwnerStatus(order.getStatus()));
            resp.setAmount(order.getAmount());
            return resp;
        }).collect(Collectors.toList());
    }

    @Override
    public OwnerDto.EarningsSummary getOwnerSummary(Long ownerId) {
        List<Order> orders = listOrdersForOwner(ownerId);
        BigDecimal todayEarnings = BigDecimal.ZERO;
        BigDecimal totalEarnings = BigDecimal.ZERO;
        int pendingSettlement = 0;

        LocalDate today = LocalDate.now();

        for (Order order : orders) {
            if ("COMPLETED".equals(order.getStatus())) {
                totalEarnings = totalEarnings.add(nullSafe(order.getAmount()));
                LocalDate endDate = toLocalDate(order.getEndTime(), order.getUpdatedAt());
                if (today.equals(endDate)) {
                    todayEarnings = todayEarnings.add(nullSafe(order.getAmount()));
                }
            }
            if ("PAID".equals(order.getStatus()) || "RENTING".equals(order.getStatus())) {
                pendingSettlement++;
            }
        }

        int rentingCount = Math.toIntExact(accountService.count(new QueryWrapper<GameAccount>()
                .eq("owner_id", ownerId)
                .eq("status", "RENTED")));

        OwnerDto.EarningsSummary summary = new OwnerDto.EarningsSummary();
        summary.setTodayEarnings(todayEarnings);
        summary.setTotalEarnings(totalEarnings);
        summary.setRentingCount(rentingCount);
        summary.setPendingSettlementCount(pendingSettlement);
        return summary;
    }

    @Override
    public List<BigDecimal> getOwnerTrend(Long ownerId, String range) {
        List<Order> orders = listOrdersForOwner(ownerId).stream()
                .filter(order -> "COMPLETED".equals(order.getStatus()))
                .collect(Collectors.toList());

        if ("month".equalsIgnoreCase(range)) {
            return buildWeeklyTrend(orders, 12);
        }
        return buildDailyTrend(orders, 7);
    }

    private OrderDto.OrderResponse toOrderResponse(Order order, GameAccount account) {
        OrderDto.OrderResponse resp = new OrderDto.OrderResponse();
        resp.setId(order.getId());
        resp.setOrderNo(order.getOrderNo());
        resp.setAccountId(order.getAccountId());
        resp.setStatus(order.getStatus());
        resp.setRentAmount(order.getAmount());
        resp.setDepositAmount(order.getDeposit());
        resp.setTotalAmount(nullSafe(order.getAmount()).add(nullSafe(order.getDeposit())));
        resp.setStartTime(order.getStartTime());
        resp.setEndTime(order.getEndTime());
        resp.setCreatedAt(order.getCreatedAt());
        resp.setUpdatedAt(order.getUpdatedAt());

        if (account != null) {
            resp.setAccountTitle(account.getTitle());
            resp.setAccountGameName(account.getGameName());
            resp.setDurationHours(calculateDurationHours(order, account));
        }

        return resp;
    }

    private Integer calculateDurationHours(Order order, GameAccount account) {
        if (order.getAmount() == null || account == null || account.getHourlyPrice() == null) {
            return null;
        }
        if (account.getHourlyPrice().compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }
        return order.getAmount()
                .divide(account.getHourlyPrice(), 0, RoundingMode.HALF_UP)
                .intValue();
    }

    private String mapOwnerStatus(String status) {
        if ("PENDING".equals(status)) {
            return "PENDING_SHIP";
        }
        if ("RENTING".equals(status)) {
            return "RENTING";
        }
        if ("COMPLETED".equals(status)) {
            return "SETTLED";
        }
        return status;
    }

    private List<Order> listOrdersForOwner(Long ownerId) {
        List<GameAccount> accounts = accountService.list(new QueryWrapper<GameAccount>()
                .eq("owner_id", ownerId));
        if (accounts.isEmpty()) {
            return Collections.emptyList();
        }

        List<Long> accountIds = accounts.stream()
                .map(GameAccount::getId)
                .collect(Collectors.toList());

        return this.list(new QueryWrapper<Order>()
                .in("account_id", accountIds)
                .orderByDesc("created_at"));
    }

    private BigDecimal nullSafe(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private LocalDate toLocalDate(LocalDateTime primary, LocalDateTime fallback) {
        if (primary != null) {
            return primary.toLocalDate();
        }
        if (fallback != null) {
            return fallback.toLocalDate();
        }
        return LocalDate.MIN;
    }

    private List<BigDecimal> buildDailyTrend(List<Order> orders, int days) {
        List<BigDecimal> values = new ArrayList<>();
        LocalDate today = LocalDate.now();

        for (int i = days - 1; i >= 0; i--) {
            LocalDate target = today.minusDays(i);
            BigDecimal sum = BigDecimal.ZERO;
            for (Order order : orders) {
                LocalDate endDate = toLocalDate(order.getEndTime(), order.getUpdatedAt());
                if (target.equals(endDate)) {
                    sum = sum.add(nullSafe(order.getAmount()));
                }
            }
            values.add(sum);
        }
        return values;
    }

    private List<BigDecimal> buildWeeklyTrend(List<Order> orders, int weeks) {
        List<BigDecimal> values = new ArrayList<>();
        LocalDate today = LocalDate.now();
        LocalDate currentWeekStart = today.with(DayOfWeek.MONDAY);

        for (int i = weeks - 1; i >= 0; i--) {
            LocalDate start = currentWeekStart.minusWeeks(i);
            LocalDate end = start.plusDays(6);
            BigDecimal sum = BigDecimal.ZERO;
            for (Order order : orders) {
                LocalDate endDate = toLocalDate(order.getEndTime(), order.getUpdatedAt());
                if ((endDate.isEqual(start) || endDate.isAfter(start))
                        && (endDate.isEqual(end) || endDate.isBefore(end))) {
                    sum = sum.add(nullSafe(order.getAmount()));
                }
            }
            values.add(sum);
        }
        return values;
    }

    @Override
    public OrderDto.CredentialsResponse getCredentials(Long orderId, Long userId) {
        Order order = this.getById(orderId);
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }

        // 校验权限：必须是租户本人
        if (!order.getRenterId().equals(userId)) {
            log.warn("非法访问凭证: orderId={}, userId={}", orderId, userId);
            throw new BusinessException(403, "无权查看此订单");
        }

        // 校验状态：必须是租赁中或已支付
        if (!"RENTING".equals(order.getStatus()) && !"PAID".equals(order.getStatus())) {
            throw new BusinessException(400, "订单未支付或已结束，无法查看密码");
        }

        GameAccount account = accountService.getById(order.getAccountId());
        if (account == null) {
            throw new BusinessException(500, "关联账号异常");
        }

        try {
            String plainJson = credentialCipher.decrypt(account.getCredentials());
            Map<String, String> creds = objectMapper.readValue(plainJson,
                    new TypeReference<Map<String, String>>() {
                    });
            log.info("获取订单凭证: orderId={}, userId={}", orderId, userId);
            return new OrderDto.CredentialsResponse(creds.get("account"), creds.get("password"));
        } catch (IllegalStateException e) {
            // 兼容历史明文数据，读取成功后回写为密文
            return migratePlainCredentials(account, orderId, userId);
        } catch (JsonProcessingException e) {
            log.error("凭证解析失败", e);
            throw new BusinessException("凭证解析错误");
        }
    }

    private OrderDto.CredentialsResponse migratePlainCredentials(GameAccount account, Long orderId, Long userId) {
        try {
            Map<String, String> creds = objectMapper.readValue(account.getCredentials(),
                    new TypeReference<Map<String, String>>() {
                    });
            String encrypted = credentialCipher.encrypt(account.getCredentials());
            account.setCredentials(encrypted);
            accountService.updateById(account);
            log.info("凭证明文已迁移为密文: accountId={}", account.getId());
            log.info("获取订单凭证: orderId={}, userId={}", orderId, userId);
            return new OrderDto.CredentialsResponse(creds.get("account"), creds.get("password"));
        } catch (Exception ex) {
            log.error("凭证解析失败", ex);
            throw new BusinessException("凭证解析错误");
        }
    }

    @Override
    public Order getByOrderNo(String orderNo) {
        return this.getOne(new QueryWrapper<Order>().eq("order_no", orderNo));
    }
}
