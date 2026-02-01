package com.rental.backend.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.rental.backend.entity.Dispute;
import com.rental.backend.entity.GameAccount;
import com.rental.backend.entity.Order;
import com.rental.backend.entity.User;
import com.rental.backend.exception.BusinessException;
import com.rental.backend.mapper.DisputeMapper;
import com.rental.backend.service.AlipayService;
import com.rental.backend.service.DisputeService;
import com.rental.backend.service.GameAccountService;
import com.rental.backend.service.OrderService;
import com.rental.backend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Slf4j
@Service
public class DisputeServiceImpl extends ServiceImpl<DisputeMapper, Dispute> implements DisputeService {

    @Autowired
    private OrderService orderService;

    @Autowired
    private UserService userService;

    @Autowired
    private GameAccountService accountService;

    @Autowired
    private AlipayService alipayService;

    @Override
    public void create(Long orderId, Long userId, String reason, java.util.List<String> evidenceImgs) {
        Order order = orderService.getById(orderId);
        if (order == null)
            throw new BusinessException(404, "订单不存在");
        if (!order.getRenterId().equals(userId)) {
            throw new BusinessException(403, "无权提交纠纷");
        }
        if (!StringUtils.hasText(reason)) {
            throw new BusinessException(400, "请填写纠纷原因");
        }
        if (!"PAID".equals(order.getStatus()) && !"RENTING".equals(order.getStatus())
                && !"COMPLETED".equals(order.getStatus())) {
            throw new BusinessException(400, "当前订单状态不可申诉");
        }

        long existing = this.count(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Dispute>()
                .eq("order_id", orderId));
        if (existing > 0) {
            throw new BusinessException(400, "纠纷已存在");
        }

        Dispute dispute = new Dispute();
        dispute.setOrderId(orderId);
        dispute.setReason(reason);
        dispute.setEvidenceImgs(evidenceImgs);
        dispute.setStatus("PENDING");
        dispute.setCreatedAt(LocalDateTime.now());
        dispute.setUpdatedAt(LocalDateTime.now());

        this.save(dispute);

        order.setStatus("DISPUTE");
        order.setUpdatedAt(LocalDateTime.now());
        orderService.updateById(order);
    }

    @Override
    @Transactional
    public void resolve(Long id, String resolution, boolean refund) {
        Dispute dispute = this.getById(id);
        if (dispute == null)
            throw new BusinessException(404, "纠纷不存在");

        dispute.setResolution(resolution);
        dispute.setStatus(refund ? "RESOLVED_REFUND" : "RESOLVED_REJECT");
        dispute.setUpdatedAt(LocalDateTime.now());
        this.updateById(dispute);

        Order order = orderService.getById(dispute.getOrderId());
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }

        GameAccount account = accountService.getById(order.getAccountId());
        Long ownerId = account != null ? account.getOwnerId() : null;
        BigDecimal amount = order.getAmount() == null ? BigDecimal.ZERO : order.getAmount();
        BigDecimal deposit = order.getDeposit() == null ? BigDecimal.ZERO : order.getDeposit();
        BigDecimal totalAmount = amount.add(deposit);

        if (refund) {
            if ("ALIPAY".equalsIgnoreCase(order.getPaymentMethod())) {
                boolean success = alipayService.refund(order.getOrderNo(), totalAmount.toString(),
                        "纠纷退款: " + resolution);
                if (!success) {
                    throw new BusinessException(500, "支付宝退款失败");
                }
                log.info("支付宝退款成功: orderNo={}", order.getOrderNo());
            } else {
                // Refund logic: return money to renter
                User renter = userService.getById(order.getRenterId());
                if (renter != null) {
                    BigDecimal renterBalance = renter.getBalance() == null ? BigDecimal.ZERO : renter.getBalance();
                    renter.setBalance(renterBalance.add(totalAmount));
                    userService.updateById(renter);
                }
                log.info("余额退款成功: orderNo={}", order.getOrderNo());
            }
            order.setStatus("REFUNDED");
        } else {
            order.setStatus("COMPLETED");
            if (ownerId != null) {
                User owner = userService.getById(ownerId);
                if (owner != null) {
                    BigDecimal ownerBalance = owner.getBalance() == null ? BigDecimal.ZERO : owner.getBalance();
                    owner.setBalance(ownerBalance.add(totalAmount));
                    userService.updateById(owner);
                }
            }
        }
        order.setUpdatedAt(LocalDateTime.now());
        orderService.updateById(order);

        if (account != null) {
            account.setStatus("ACTIVE");
            accountService.updateById(account);
        }
    }
}
