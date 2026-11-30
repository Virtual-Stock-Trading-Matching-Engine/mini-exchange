package mini_exchange.domain;

import java.sql.Timestamp;

public class Order {
    private String stockCode;
    private Integer orderSeq;
    private String brokerCode;
    private String accountNo;
    private String side;
    private String orderType;
    private Integer price;
    private Integer qty;
    private Integer remainQty;
    private String status;
    private Timestamp createdAt;
    private Timestamp canceledAt;

    public String getStockCode() {
        return stockCode;
    }
    public void setStockCode(String stockCode) {
        this.stockCode = stockCode;
    }
    public Integer getOrderSeq() {
        return orderSeq;
    }
    public void setOrderSeq(Integer orderSeq) {
        this.orderSeq = orderSeq;
    }
    public String getBrokerCode() {
        return brokerCode;
    }
    public void setBrokerCode(String brokerCode) {
        this.brokerCode = brokerCode;
    }
    public String getAccountNo() {
        return accountNo;
    }
    public void setAccountNo(String accountNo) {
        this.accountNo = accountNo;
    }
    public String getSide() {
        return side;
    }
    public void setSide(String side) {
        this.side = side;
    }
    public String getOrderType() {
        return orderType;
    }
    public void setOrderType(String orderType) {
        this.orderType = orderType;
    }
    public Integer getPrice() {
        return price;
    }
    public void setPrice(Integer price) {
        this.price = price;
    }
    public Integer getQty() {
        return qty;
    }
    public void setQty(Integer qty) {
        this.qty = qty;
    }
    public Integer getRemainQty() {
        return remainQty;
    }
    public void setRemainQty(Integer remainQty) {
        this.remainQty = remainQty;
    }
    public String getStatus() {
        return status;
    }
    public void setStatus(String status) {
        this.status = status;
    }
    public Timestamp getCreatedAt() {
        return createdAt;
    }
    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
    public Timestamp getCanceledAt() {
        return canceledAt;
    }
    public void setCanceledAt(Timestamp canceledAt) {
        this.canceledAt = canceledAt;
    }

    public static class Book {
        private String stockCode;
        private String side;
        private Integer price;
        private Integer qty;
        private Integer orderCnt;

        public String getStockCode() {
            return stockCode;
        }
        public void setStockCode(String stockCode) {
            this.stockCode = stockCode;
        }
        public String getSide() {
            return side;
        }
        public void setSide(String side) {
            this.side = side;
        }
        public Integer getPrice() {
            return price;
        }
        public void setPrice(Integer price) {
            this.price = price;
        }
        public Integer getQty() {
            return qty;
        }
        public void setQty(Integer qty) {
            this.qty = qty;
        }
        public Integer getOrderCnt() {
            return orderCnt;
        }
        public void setOrderCnt(Integer orderCnt) {
            this.orderCnt = orderCnt;
        }
    }

    public static class Result {
        private Integer orderSeq;
        private Integer tradeCnt;
        private Integer filledQty;
        private Double avgPrice;
        private Integer alertCnt;
        private String warningLevel;

        public Integer getOrderSeq() {
            return orderSeq;
        }
        public void setOrderSeq(Integer orderSeq) {
            this.orderSeq = orderSeq;
        }
        public Integer getTradeCnt() {
            return tradeCnt;
        }
        public void setTradeCnt(Integer tradeCnt) {
            this.tradeCnt = tradeCnt;
        }
        public Integer getFilledQty() {
            return filledQty;
        }
        public void setFilledQty(Integer filledQty) {
            this.filledQty = filledQty;
        }
        public Double getAvgPrice() {
            return avgPrice;
        }
        public void setAvgPrice(Double avgPrice) {
            this.avgPrice = avgPrice;
        }
        public Integer getAlertCnt() {
            return alertCnt;
        }
        public void setAlertCnt(Integer alertCnt) {
            this.alertCnt = alertCnt;
        }
        public String getWarningLevel() {
            return warningLevel;
        }
        public void setWarningLevel(String warningLevel) {
            this.warningLevel = warningLevel;
        }
    }
}
