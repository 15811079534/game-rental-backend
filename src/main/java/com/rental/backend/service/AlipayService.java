package com.rental.backend.service;

import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.domain.AlipayTradePagePayModel;
import com.alipay.api.domain.AlipayTradeRefundModel;
import com.alipay.api.domain.AlipayTradeWapPayModel;
import com.alipay.api.internal.util.AlipaySignature;
import com.alipay.api.request.AlipayTradePagePayRequest;
import com.alipay.api.request.AlipayTradeRefundRequest;
import com.alipay.api.request.AlipayTradeWapPayRequest;
import com.alipay.api.response.AlipayTradePagePayResponse;
import com.alipay.api.response.AlipayTradeRefundResponse;
import com.alipay.api.response.AlipayTradeWapPayResponse;
import com.rental.backend.config.AlipayConfig;
import com.rental.backend.dto.PaymentDto;
import com.rental.backend.entity.Order;
import com.rental.backend.exception.BusinessException;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@Slf4j
public class AlipayService {

    @Autowired
    private AlipayConfig alipayConfig;

    private AlipayClient alipayClient;

    @PostConstruct
    public void init() {
        alipayClient = new DefaultAlipayClient(
                alipayConfig.getGatewayUrl(),
                alipayConfig.getAppId(),
                alipayConfig.getPrivateKey(),
                alipayConfig.getFormat(),
                alipayConfig.getCharset(),
                alipayConfig.getAlipayPublicKey(),
                alipayConfig.getSignType()
        );
    }

    public String createPcPayment(Order order) {
        AlipayTradePagePayRequest request = new AlipayTradePagePayRequest();
        request.setNotifyUrl(alipayConfig.getNotifyUrl());
        request.setReturnUrl(alipayConfig.getReturnUrl());

        AlipayTradePagePayModel model = new AlipayTradePagePayModel();
        model.setOutTradeNo(order.getOrderNo());
        model.setTotalAmount(order.getAmount().add(order.getDeposit()).toString());
        model.setSubject("租号订单-" + order.getOrderNo());
        model.setProductCode("FAST_INSTANT_TRADE_PAY");

        request.setBizModel(model);

        try {
            AlipayTradePagePayResponse response = alipayClient.pageExecute(request);
            if (response.isSuccess()) {
                return response.getBody();
            } else {
                throw new BusinessException(500, "创建支付失败: " + response.getSubMsg());
            }
        } catch (AlipayApiException e) {
            log.error("Alipay PC payment error", e);
            throw new BusinessException(500, "支付接口调用失败");
        }
    }

    public String createWapPayment(Order order) {
        AlipayTradeWapPayRequest request = new AlipayTradeWapPayRequest();
        request.setNotifyUrl(alipayConfig.getNotifyUrl());
        request.setReturnUrl(alipayConfig.getReturnUrl());

        AlipayTradeWapPayModel model = new AlipayTradeWapPayModel();
        model.setOutTradeNo(order.getOrderNo());
        model.setTotalAmount(order.getAmount().add(order.getDeposit()).toString());
        model.setSubject("租号订单-" + order.getOrderNo());
        model.setProductCode("QUICK_WAP_WAY");

        request.setBizModel(model);

        try {
            AlipayTradeWapPayResponse response = alipayClient.pageExecute(request);
            if (response.isSuccess()) {
                return response.getBody();
            } else {
                throw new BusinessException(500, "创建支付失败: " + response.getSubMsg());
            }
        } catch (AlipayApiException e) {
            log.error("Alipay WAP payment error", e);
            throw new BusinessException(500, "支付接口调用失败");
        }
    }

    public boolean refund(PaymentDto.RefundRequest request) {
        AlipayTradeRefundRequest alipayRequest = new AlipayTradeRefundRequest();
        AlipayTradeRefundModel model = new AlipayTradeRefundModel();
        // 这里假设 orderId 已经转换为了 orderNo，或者需要在 Service 层处理
        // 为了简化，这里暂时不实现完整逻辑，等待 OrderService 调用
        return false;
    }

    public boolean refund(String orderNo, String amount, String reason) {
        AlipayTradeRefundRequest request = new AlipayTradeRefundRequest();
        AlipayTradeRefundModel model = new AlipayTradeRefundModel();
        model.setOutTradeNo(orderNo);
        model.setRefundAmount(amount);
        model.setRefundReason(reason);

        request.setBizModel(model);

        try {
            AlipayTradeRefundResponse response = alipayClient.execute(request);
            if (response.isSuccess()) {
                return true;
            } else {
                log.error("Refund failed: {}", response.getSubMsg());
                return false;
            }
        } catch (AlipayApiException e) {
            log.error("Alipay refund error", e);
            return false;
        }
    }

    public boolean verifySignature(Map<String, String> params) {
        try {
            return AlipaySignature.rsaCheckV1(
                    params,
                    alipayConfig.getAlipayPublicKey(),
                    alipayConfig.getCharset(),
                    alipayConfig.getSignType()
            );
        } catch (AlipayApiException e) {
            log.error("Signature verification failed", e);
            return false;
        }
    }

    public String getAppId() {
        return alipayConfig.getAppId();
    }
}
