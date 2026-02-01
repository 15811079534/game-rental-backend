package com.rental.backend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.rental.backend.dto.OwnerDto;
import com.rental.backend.dto.OrderDto;
import com.rental.backend.entity.Order;
import java.math.BigDecimal;
import java.util.List;

public interface OrderService extends IService<Order> {
    Order create(OrderDto.CreateRequest request);

    void pay(Long orderId, Long userId, String method);

    void complete(Long orderId, Long userId);

    void cancel(Long orderId, Long userId);

    void extend(Long orderId, Long userId, Integer durationHours);

    List<OrderDto.OrderResponse> listMy(Long userId);

    OrderDto.OrderResponse getDetail(Long orderId, Long userId);

    List<OrderDto.OwnerOrderResponse> listOwnerOrders(Long ownerId);

    OwnerDto.EarningsSummary getOwnerSummary(Long ownerId);

    List<BigDecimal> getOwnerTrend(Long ownerId, String range);

    OrderDto.CredentialsResponse getCredentials(Long orderId, Long userId);

    Order getByOrderNo(String orderNo);
}
