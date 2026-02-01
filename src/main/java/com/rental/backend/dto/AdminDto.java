package com.rental.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class AdminDto {

    // ========== 用户管理 ==========
    public static class UserListRequest {
        private Integer page = 1;
        private Integer size = 20;
        private String keyword;
        private String role;
        private String type;
        private Boolean isVerified;
        private String status;

        public Integer getPage() { return page; }
        public void setPage(Integer page) { this.page = page; }
        public Integer getSize() { return size; }
        public void setSize(Integer size) { this.size = size; }
        public String getKeyword() { return keyword; }
        public void setKeyword(String keyword) { this.keyword = keyword; }
        public String getRole() { return role; }
        public void setRole(String role) { this.role = role; }
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        public Boolean getIsVerified() { return isVerified; }
        public void setIsVerified(Boolean isVerified) { this.isVerified = isVerified; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
    }

    public static class UserResponse {
        private Long id;
        private String username;
        private String nickname;
        private String role;
        private String type;
        private BigDecimal balance;
        private Boolean isVerified;
        private String realName;
        private String phone;
        private String status;
        private LocalDateTime createdAt;
        private Integer orderCount;
        private Integer accountCount;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getNickname() { return nickname; }
        public void setNickname(String nickname) { this.nickname = nickname; }
        public String getRole() { return role; }
        public void setRole(String role) { this.role = role; }
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        public BigDecimal getBalance() { return balance; }
        public void setBalance(BigDecimal balance) { this.balance = balance; }
        public Boolean getIsVerified() { return isVerified; }
        public void setIsVerified(Boolean isVerified) { this.isVerified = isVerified; }
        public String getRealName() { return realName; }
        public void setRealName(String realName) { this.realName = realName; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public LocalDateTime getCreatedAt() { return createdAt; }
        public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
        public Integer getOrderCount() { return orderCount; }
        public void setOrderCount(Integer orderCount) { this.orderCount = orderCount; }
        public Integer getAccountCount() { return accountCount; }
        public void setAccountCount(Integer accountCount) { this.accountCount = accountCount; }
    }

    public static class UserPageResponse {
        private List<UserResponse> list;
        private Long total;
        private Integer page;
        private Integer size;

        public List<UserResponse> getList() { return list; }
        public void setList(List<UserResponse> list) { this.list = list; }
        public Long getTotal() { return total; }
        public void setTotal(Long total) { this.total = total; }
        public Integer getPage() { return page; }
        public void setPage(Integer page) { this.page = page; }
        public Integer getSize() { return size; }
        public void setSize(Integer size) { this.size = size; }
    }

    public static class StatusUpdateRequest {
        private String status;
        private String reason;

        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }
    }

    // ========== 统计数据 ==========
    public static class DashboardStats {
        private Long todayOrders;
        private BigDecimal todayRevenue;
        private Long newUsers;
        private Long activeAccounts;
        private Long pendingAudit;
        private Long pendingWithdraw;
        private Long pendingDispute;
        private Long pendingVerify;

        public Long getTodayOrders() { return todayOrders; }
        public void setTodayOrders(Long todayOrders) { this.todayOrders = todayOrders; }
        public BigDecimal getTodayRevenue() { return todayRevenue; }
        public void setTodayRevenue(BigDecimal todayRevenue) { this.todayRevenue = todayRevenue; }
        public Long getNewUsers() { return newUsers; }
        public void setNewUsers(Long newUsers) { this.newUsers = newUsers; }
        public Long getActiveAccounts() { return activeAccounts; }
        public void setActiveAccounts(Long activeAccounts) { this.activeAccounts = activeAccounts; }
        public Long getPendingAudit() { return pendingAudit; }
        public void setPendingAudit(Long pendingAudit) { this.pendingAudit = pendingAudit; }
        public Long getPendingWithdraw() { return pendingWithdraw; }
        public void setPendingWithdraw(Long pendingWithdraw) { this.pendingWithdraw = pendingWithdraw; }
        public Long getPendingDispute() { return pendingDispute; }
        public void setPendingDispute(Long pendingDispute) { this.pendingDispute = pendingDispute; }
        public Long getPendingVerify() { return pendingVerify; }
        public void setPendingVerify(Long pendingVerify) { this.pendingVerify = pendingVerify; }
    }

    // ========== 账号管理 ==========
    public static class AccountListRequest {
        private Integer page = 1;
        private Integer size = 20;
        private String keyword;
        private String gameName;
        private String status;

        public Integer getPage() { return page; }
        public void setPage(Integer page) { this.page = page; }
        public Integer getSize() { return size; }
        public void setSize(Integer size) { this.size = size; }
        public String getKeyword() { return keyword; }
        public void setKeyword(String keyword) { this.keyword = keyword; }
        public String getGameName() { return gameName; }
        public void setGameName(String gameName) { this.gameName = gameName; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
    }

    public static class AccountResponse {
        private Long id;
        private String title;
        private String gameName;
        private String level;
        private BigDecimal hourlyPrice;
        private BigDecimal deposit;
        private String status;
        private Double rating;
        private Integer rentCount;
        private Long ownerId;
        private String ownerName;
        private List<String> images;
        private List<String> tags;
        private LocalDateTime createdAt;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getGameName() { return gameName; }
        public void setGameName(String gameName) { this.gameName = gameName; }
        public String getLevel() { return level; }
        public void setLevel(String level) { this.level = level; }
        public BigDecimal getHourlyPrice() { return hourlyPrice; }
        public void setHourlyPrice(BigDecimal hourlyPrice) { this.hourlyPrice = hourlyPrice; }
        public BigDecimal getDeposit() { return deposit; }
        public void setDeposit(BigDecimal deposit) { this.deposit = deposit; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public Double getRating() { return rating; }
        public void setRating(Double rating) { this.rating = rating; }
        public Integer getRentCount() { return rentCount; }
        public void setRentCount(Integer rentCount) { this.rentCount = rentCount; }
        public Long getOwnerId() { return ownerId; }
        public void setOwnerId(Long ownerId) { this.ownerId = ownerId; }
        public String getOwnerName() { return ownerName; }
        public void setOwnerName(String ownerName) { this.ownerName = ownerName; }
        public List<String> getImages() { return images; }
        public void setImages(List<String> images) { this.images = images; }
        public List<String> getTags() { return tags; }
        public void setTags(List<String> tags) { this.tags = tags; }
        public LocalDateTime getCreatedAt() { return createdAt; }
        public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    }

    public static class AccountPageResponse {
        private List<AccountResponse> list;
        private Long total;
        private Integer page;
        private Integer size;

        public List<AccountResponse> getList() { return list; }
        public void setList(List<AccountResponse> list) { this.list = list; }
        public Long getTotal() { return total; }
        public void setTotal(Long total) { this.total = total; }
        public Integer getPage() { return page; }
        public void setPage(Integer page) { this.page = page; }
        public Integer getSize() { return size; }
        public void setSize(Integer size) { this.size = size; }
    }

    // ========== 订单管理 ==========
    public static class OrderListRequest {
        private Integer page = 1;
        private Integer size = 20;
        private String keyword;
        private String status;

        public Integer getPage() { return page; }
        public void setPage(Integer page) { this.page = page; }
        public Integer getSize() { return size; }
        public void setSize(Integer size) { this.size = size; }
        public String getKeyword() { return keyword; }
        public void setKeyword(String keyword) { this.keyword = keyword; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
    }

    public static class OrderResponse {
        private Long id;
        private String orderNo;
        private Long renterId;
        private String renterName;
        private Long accountId;
        private String accountTitle;
        private String gameName;
        private String status;
        private BigDecimal amount;
        private BigDecimal deposit;
        private LocalDateTime startTime;
        private LocalDateTime endTime;
        private LocalDateTime createdAt;
        private Boolean hasDispute;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getOrderNo() { return orderNo; }
        public void setOrderNo(String orderNo) { this.orderNo = orderNo; }
        public Long getRenterId() { return renterId; }
        public void setRenterId(Long renterId) { this.renterId = renterId; }
        public String getRenterName() { return renterName; }
        public void setRenterName(String renterName) { this.renterName = renterName; }
        public Long getAccountId() { return accountId; }
        public void setAccountId(Long accountId) { this.accountId = accountId; }
        public String getAccountTitle() { return accountTitle; }
        public void setAccountTitle(String accountTitle) { this.accountTitle = accountTitle; }
        public String getGameName() { return gameName; }
        public void setGameName(String gameName) { this.gameName = gameName; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public BigDecimal getAmount() { return amount; }
        public void setAmount(BigDecimal amount) { this.amount = amount; }
        public BigDecimal getDeposit() { return deposit; }
        public void setDeposit(BigDecimal deposit) { this.deposit = deposit; }
        public LocalDateTime getStartTime() { return startTime; }
        public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
        public LocalDateTime getEndTime() { return endTime; }
        public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
        public LocalDateTime getCreatedAt() { return createdAt; }
        public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
        public Boolean getHasDispute() { return hasDispute; }
        public void setHasDispute(Boolean hasDispute) { this.hasDispute = hasDispute; }
    }

    public static class OrderPageResponse {
        private List<OrderResponse> list;
        private Long total;
        private Integer page;
        private Integer size;

        public List<OrderResponse> getList() { return list; }
        public void setList(List<OrderResponse> list) { this.list = list; }
        public Long getTotal() { return total; }
        public void setTotal(Long total) { this.total = total; }
        public Integer getPage() { return page; }
        public void setPage(Integer page) { this.page = page; }
        public Integer getSize() { return size; }
        public void setSize(Integer size) { this.size = size; }
    }

    public static class AuditAccountResponse {
        private Long id;
        private String title;
        private String gameName;
        private BigDecimal hourlyPrice;
        private String status;
        private Long ownerId;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getGameName() {
            return gameName;
        }

        public void setGameName(String gameName) {
            this.gameName = gameName;
        }

        public BigDecimal getHourlyPrice() {
            return hourlyPrice;
        }

        public void setHourlyPrice(BigDecimal hourlyPrice) {
            this.hourlyPrice = hourlyPrice;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public Long getOwnerId() {
            return ownerId;
        }

        public void setOwnerId(Long ownerId) {
            this.ownerId = ownerId;
        }
    }

    public static class DisputeResponse {
        private Long id;
        private String orderNo;
        private String renter;
        private String reason;
        private String status;
        private BigDecimal amount;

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

        public String getRenter() {
            return renter;
        }

        public void setRenter(String renter) {
            this.renter = renter;
        }

        public String getReason() {
            return reason;
        }

        public void setReason(String reason) {
            this.reason = reason;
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
