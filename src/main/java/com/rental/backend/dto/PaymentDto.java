package com.rental.backend.dto;

import lombok.Data;

import java.math.BigDecimal;

public class PaymentDto {

    @Data
    public static class PayRequest {
        private Long orderId;
        private String subject;
        private BigDecimal amount;
        private String platform; // "PC" or "WAP"
    }

    @Data
    public static class PayResponse {
        private String form; // HTML form content
        private String orderNo;
    }

    @Data
    public static class RefundRequest {
        private Long orderId;
        private String reason;
        private BigDecimal amount;
    }
}
