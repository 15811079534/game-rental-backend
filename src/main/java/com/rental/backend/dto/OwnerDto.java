package com.rental.backend.dto;

import java.math.BigDecimal;

public class OwnerDto {

    public static class EarningsSummary {
        private BigDecimal todayEarnings;
        private BigDecimal totalEarnings;
        private Integer rentingCount;
        private Integer pendingSettlementCount;

        public BigDecimal getTodayEarnings() {
            return todayEarnings;
        }

        public void setTodayEarnings(BigDecimal todayEarnings) {
            this.todayEarnings = todayEarnings;
        }

        public BigDecimal getTotalEarnings() {
            return totalEarnings;
        }

        public void setTotalEarnings(BigDecimal totalEarnings) {
            this.totalEarnings = totalEarnings;
        }

        public Integer getRentingCount() {
            return rentingCount;
        }

        public void setRentingCount(Integer rentingCount) {
            this.rentingCount = rentingCount;
        }

        public Integer getPendingSettlementCount() {
            return pendingSettlementCount;
        }

        public void setPendingSettlementCount(Integer pendingSettlementCount) {
            this.pendingSettlementCount = pendingSettlementCount;
        }
    }
}
