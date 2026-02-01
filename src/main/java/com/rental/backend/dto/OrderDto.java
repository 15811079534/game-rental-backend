package com.rental.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class OrderDto {

    public static class CredentialsResponse {
        private String account;
        private String password;
        private String type; // GAME, STEAM, etc.

        public CredentialsResponse(String account, String password) {
            this.account = account;
            this.password = password;
        }

        public String getAccount() {
            return account;
        }

        public void setAccount(String account) {
            this.account = account;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }
    }

    public static class CreateRequest {
        private Long renterId;
        private Long accountId;
        private Integer durationHours;

        public Long getRenterId() {
            return renterId;
        }

        public void setRenterId(Long renterId) {
            this.renterId = renterId;
        }

        public Long getAccountId() {
            return accountId;
        }

        public void setAccountId(Long accountId) {
            this.accountId = accountId;
        }

        public Integer getDurationHours() {
            return durationHours;
        }

        public void setDurationHours(Integer durationHours) {
            this.durationHours = durationHours;
        }
    }

    public static class ExtendRequest {
        private Integer durationHours;

        public Integer getDurationHours() {
            return durationHours;
        }

        public void setDurationHours(Integer durationHours) {
            this.durationHours = durationHours;
        }
    }

    public static class DisputeRequest {
        private String reason;
        private java.util.List<String> evidenceImgs;

        public String getReason() {
            return reason;
        }

        public void setReason(String reason) {
            this.reason = reason;
        }

        public java.util.List<String> getEvidenceImgs() {
            return evidenceImgs;
        }

        public void setEvidenceImgs(java.util.List<String> evidenceImgs) {
            this.evidenceImgs = evidenceImgs;
        }
    }

    public static class OrderResponse {
        private Long id;
        private String orderNo;
        private Long accountId;
        private String accountTitle;
        private String accountGameName;
        private String status;
        private BigDecimal rentAmount;
        private BigDecimal depositAmount;
        private BigDecimal totalAmount;
        private Integer durationHours;
        private LocalDateTime startTime;
        private LocalDateTime endTime;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getOrderNo() {
            return orderNo;
        }

        public void setOrderNo(String orderNo) {
            this.orderNo = orderNo;
        }

        public Long getAccountId() {
            return accountId;
        }

        public void setAccountId(Long accountId) {
            this.accountId = accountId;
        }

        public String getAccountTitle() {
            return accountTitle;
        }

        public void setAccountTitle(String accountTitle) {
            this.accountTitle = accountTitle;
        }

        public String getAccountGameName() {
            return accountGameName;
        }

        public void setAccountGameName(String accountGameName) {
            this.accountGameName = accountGameName;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public BigDecimal getRentAmount() {
            return rentAmount;
        }

        public void setRentAmount(BigDecimal rentAmount) {
            this.rentAmount = rentAmount;
        }

        public BigDecimal getDepositAmount() {
            return depositAmount;
        }

        public void setDepositAmount(BigDecimal depositAmount) {
            this.depositAmount = depositAmount;
        }

        public BigDecimal getTotalAmount() {
            return totalAmount;
        }

        public void setTotalAmount(BigDecimal totalAmount) {
            this.totalAmount = totalAmount;
        }

        public Integer getDurationHours() {
            return durationHours;
        }

        public void setDurationHours(Integer durationHours) {
            this.durationHours = durationHours;
        }

        public LocalDateTime getStartTime() {
            return startTime;
        }

        public void setStartTime(LocalDateTime startTime) {
            this.startTime = startTime;
        }

        public LocalDateTime getEndTime() {
            return endTime;
        }

        public void setEndTime(LocalDateTime endTime) {
            this.endTime = endTime;
        }

        public LocalDateTime getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
        }

        public LocalDateTime getUpdatedAt() {
            return updatedAt;
        }

        public void setUpdatedAt(LocalDateTime updatedAt) {
            this.updatedAt = updatedAt;
        }
    }

    public static class OwnerOrderResponse {
        private String id;
        private String title;
        private String status;
        private BigDecimal amount;

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public BigDecimal getAmount() {
            return amount;
        }

        public void setAmount(BigDecimal amount) {
            this.amount = amount;
        }
    }
}
