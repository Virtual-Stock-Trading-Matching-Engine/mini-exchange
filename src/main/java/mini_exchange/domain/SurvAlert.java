package mini_exchange.domain;

import java.sql.Timestamp;

public class SurvAlert {
    private Integer alertId;
    private String stockCode;
    private Integer refOrderSeq;
    private Integer refTradeId;
    private String alertType;
    private String detail;
    private Timestamp detectedAt;
    private String brokerCode;
    private String accountNo;

    public Integer getAlertId() {
        return alertId;
    }
    public void setAlertId(Integer alertId) {
        this.alertId = alertId;
    }
    public String getStockCode() {
        return stockCode;
    }
    public void setStockCode(String stockCode) {
        this.stockCode = stockCode;
    }
    public Integer getRefOrderSeq() {
        return refOrderSeq;
    }
    public void setRefOrderSeq(Integer refOrderSeq) {
        this.refOrderSeq = refOrderSeq;
    }
    public Integer getRefTradeId() {
        return refTradeId;
    }
    public void setRefTradeId(Integer refTradeId) {
        this.refTradeId = refTradeId;
    }
    public String getAlertType() {
        return alertType;
    }
    public void setAlertType(String alertType) {
        this.alertType = alertType;
    }
    public String getDetail() {
        return detail;
    }
    public void setDetail(String detail) {
        this.detail = detail;
    }
    public Timestamp getDetectedAt() {
        return detectedAt;
    }
    public void setDetectedAt(Timestamp detectedAt) {
        this.detectedAt = detectedAt;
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

    public static class Count {
        private String stockCode;
        private String alertType;
        private String brokerCode;
        private Integer alertCnt;

        public String getStockCode() {
            return stockCode;
        }
        public void setStockCode(String stockCode) {
            this.stockCode = stockCode;
        }
        public String getAlertType() {
            return alertType;
        }
        public void setAlertType(String alertType) {
            this.alertType = alertType;
        }
        public String getBrokerCode() {
            return brokerCode;
        }
        public void setBrokerCode(String brokerCode) {
            this.brokerCode = brokerCode;
        }
        public Integer getAlertCnt() {
            return alertCnt;
        }
        public void setAlertCnt(Integer alertCnt) {
            this.alertCnt = alertCnt;
        }
    }

    public static class Search {
        private Timestamp from;
        private Timestamp to;
        private String stockCode;
        private String alertType;
        private String brokerCode;
        private String accountNo;

        public Timestamp getFrom() {
            return from;
        }
        public void setFrom(Timestamp from) {
            this.from = from;
        }
        public Timestamp getTo() {
            return to;
        }
        public void setTo(Timestamp to) {
            this.to = to;
        }
        public String getStockCode() {
            return stockCode;
        }
        public void setStockCode(String stockCode) {
            this.stockCode = stockCode;
        }
        public String getAlertType() {
            return alertType;
        }
        public void setAlertType(String alertType) {
            this.alertType = alertType;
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
    }
}
