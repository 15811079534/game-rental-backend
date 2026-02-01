package com.rental.backend.dto;

import java.math.BigDecimal;
import java.util.List;

public class AccountDto {

    public static class SearchRequest {
        private String keyword;
        private String gameName;
        private BigDecimal minPrice;
        private BigDecimal maxPrice;
        private String sortBy;
        private String sortOrder;
        private List<String> tags;
        private String accountType;
        private String assetValue;
        private String escapePermission;

        public String getKeyword() {
            return keyword;
        }

        public void setKeyword(String keyword) {
            this.keyword = keyword;
        }

        public String getGameName() {
            return gameName;
        }

        public void setGameName(String gameName) {
            this.gameName = gameName;
        }

        public BigDecimal getMinPrice() {
            return minPrice;
        }

        public void setMinPrice(BigDecimal minPrice) {
            this.minPrice = minPrice;
        }

        public BigDecimal getMaxPrice() {
            return maxPrice;
        }

        public void setMaxPrice(BigDecimal maxPrice) {
            this.maxPrice = maxPrice;
        }

        public String getSortBy() {
            return sortBy;
        }

        public void setSortBy(String sortBy) {
            this.sortBy = sortBy;
        }

        public String getSortOrder() {
            return sortOrder;
        }

        public void setSortOrder(String sortOrder) {
            this.sortOrder = sortOrder;
        }

        public List<String> getTags() {
            return tags;
        }

        public void setTags(List<String> tags) {
            this.tags = tags;
        }

        public String getAccountType() {
            return accountType;
        }

        public void setAccountType(String accountType) {
            this.accountType = accountType;
        }

        public String getAssetValue() {
            return assetValue;
        }

        public void setAssetValue(String assetValue) {
            this.assetValue = assetValue;
        }

        public String getEscapePermission() {
            return escapePermission;
        }

        public void setEscapePermission(String escapePermission) {
            this.escapePermission = escapePermission;
        }
    }

    public static class PublishRequest {
        private Long ownerId;
        private String gameName;
        private String title;
        private String description;
        private String level;
        private BigDecimal hourlyPrice;
        private BigDecimal deposit;
        private Integer depositRatio;
        private List<String> images;
        private String rentalRules;
        private List<String> tags;
        private String accountType;
        private String assetValue;
        private String escapePermission;
        private String account;
        private String password;

        public Long getOwnerId() {
            return ownerId;
        }

        public void setOwnerId(Long ownerId) {
            this.ownerId = ownerId;
        }

        public String getGameName() {
            return gameName;
        }

        public void setGameName(String gameName) {
            this.gameName = gameName;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public String getLevel() {
            return level;
        }

        public void setLevel(String level) {
            this.level = level;
        }

        public BigDecimal getHourlyPrice() {
            return hourlyPrice;
        }

        public void setHourlyPrice(BigDecimal hourlyPrice) {
            this.hourlyPrice = hourlyPrice;
        }

        public BigDecimal getDeposit() {
            return deposit;
        }

        public void setDeposit(BigDecimal deposit) {
            this.deposit = deposit;
        }

        public Integer getDepositRatio() {
            return depositRatio;
        }

        public void setDepositRatio(Integer depositRatio) {
            this.depositRatio = depositRatio;
        }

        public List<String> getImages() {
            return images;
        }

        public void setImages(List<String> images) {
            this.images = images;
        }

        public String getRentalRules() {
            return rentalRules;
        }

        public void setRentalRules(String rentalRules) {
            this.rentalRules = rentalRules;
        }

        public List<String> getTags() {
            return tags;
        }

        public void setTags(List<String> tags) {
            this.tags = tags;
        }

        public String getAccountType() {
            return accountType;
        }

        public void setAccountType(String accountType) {
            this.accountType = accountType;
        }

        public String getAssetValue() {
            return assetValue;
        }

        public void setAssetValue(String assetValue) {
            this.assetValue = assetValue;
        }

        public String getEscapePermission() {
            return escapePermission;
        }

        public void setEscapePermission(String escapePermission) {
            this.escapePermission = escapePermission;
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

    public static class UpdateRequest {
        private String gameName;
        private String title;
        private String description;
        private String level;
        private BigDecimal hourlyPrice;
        private BigDecimal deposit;
        private Integer depositRatio;
        private List<String> images;
        private String rentalRules;
        private List<String> tags;
        private String accountType;
        private String assetValue;
        private String escapePermission;

        public String getGameName() {
            return gameName;
        }

        public void setGameName(String gameName) {
            this.gameName = gameName;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public String getLevel() {
            return level;
        }

        public void setLevel(String level) {
            this.level = level;
        }

        public BigDecimal getHourlyPrice() {
            return hourlyPrice;
        }

        public void setHourlyPrice(BigDecimal hourlyPrice) {
            this.hourlyPrice = hourlyPrice;
        }

        public BigDecimal getDeposit() {
            return deposit;
        }

        public void setDeposit(BigDecimal deposit) {
            this.deposit = deposit;
        }

        public Integer getDepositRatio() {
            return depositRatio;
        }

        public void setDepositRatio(Integer depositRatio) {
            this.depositRatio = depositRatio;
        }

        public List<String> getImages() {
            return images;
        }

        public void setImages(List<String> images) {
            this.images = images;
        }

        public String getRentalRules() {
            return rentalRules;
        }

        public void setRentalRules(String rentalRules) {
            this.rentalRules = rentalRules;
        }

        public List<String> getTags() {
            return tags;
        }

        public void setTags(List<String> tags) {
            this.tags = tags;
        }

        public String getAccountType() {
            return accountType;
        }

        public void setAccountType(String accountType) {
            this.accountType = accountType;
        }

        public String getAssetValue() {
            return assetValue;
        }

        public void setAssetValue(String assetValue) {
            this.assetValue = assetValue;
        }

        public String getEscapePermission() {
            return escapePermission;
        }

        public void setEscapePermission(String escapePermission) {
            this.escapePermission = escapePermission;
        }
    }

    public static class ReportRequest {
        private String reason;

        public String getReason() {
            return reason;
        }

        public void setReason(String reason) {
            this.reason = reason;
        }
    }

    public static class AccountResponse {
        private Long id;
        private String title;
        private String gameName;
        private BigDecimal hourlyPrice;
        private BigDecimal deposit;
        private Integer depositRatio;
        private String level;
        private String description;
        private List<String> images;
        private String rentalRules;
        private String status;
        private Double ownerCreditScore;
        private Double rating;
        private List<String> tags;
        private Integer rentCount;
        private String accountType;
        private String assetValue;
        private String escapePermission;
        private java.time.LocalDateTime createdAt;
        private java.time.LocalDateTime updatedAt;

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

        public BigDecimal getDeposit() {
            return deposit;
        }

        public void setDeposit(BigDecimal deposit) {
            this.deposit = deposit;
        }

        public Integer getDepositRatio() {
            return depositRatio;
        }

        public void setDepositRatio(Integer depositRatio) {
            this.depositRatio = depositRatio;
        }

        public String getLevel() {
            return level;
        }

        public void setLevel(String level) {
            this.level = level;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public List<String> getImages() {
            return images;
        }

        public void setImages(List<String> images) {
            this.images = images;
        }

        public String getRentalRules() {
            return rentalRules;
        }

        public void setRentalRules(String rentalRules) {
            this.rentalRules = rentalRules;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public Double getOwnerCreditScore() {
            return ownerCreditScore;
        }

        public void setOwnerCreditScore(Double ownerCreditScore) {
            this.ownerCreditScore = ownerCreditScore;
        }

        public Double getRating() {
            return rating;
        }

        public void setRating(Double rating) {
            this.rating = rating;
        }

        public List<String> getTags() {
            return tags;
        }

        public void setTags(List<String> tags) {
            this.tags = tags;
        }

        public Integer getRentCount() {
            return rentCount;
        }

        public void setRentCount(Integer rentCount) {
            this.rentCount = rentCount;
        }

        public String getAccountType() {
            return accountType;
        }

        public void setAccountType(String accountType) {
            this.accountType = accountType;
        }

        public String getAssetValue() {
            return assetValue;
        }

        public void setAssetValue(String assetValue) {
            this.assetValue = assetValue;
        }

        public String getEscapePermission() {
            return escapePermission;
        }

        public void setEscapePermission(String escapePermission) {
            this.escapePermission = escapePermission;
        }

        public java.time.LocalDateTime getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(java.time.LocalDateTime createdAt) {
            this.createdAt = createdAt;
        }

        public java.time.LocalDateTime getUpdatedAt() {
            return updatedAt;
        }

        public void setUpdatedAt(java.time.LocalDateTime updatedAt) {
            this.updatedAt = updatedAt;
        }
    }
}
