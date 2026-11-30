package mini_exchange.domain;

public class Broker {
    private String brokerCode;
    private String brokerName;
    private String status;
    private Integer alertCount;

    public String getBrokerCode() {
        return brokerCode;
    }
    public void setBrokerCode(String brokerCode) {
        this.brokerCode = brokerCode;
    }
    public String getBrokerName() {
        return brokerName;
    }
    public void setBrokerName(String brokerName) {
        this.brokerName = brokerName;
    }
    public String getStatus() {
        return status;
    }
    public void setStatus(String status) {
        this.status = status;
    }
    public Integer getAlertCount() {
        return alertCount;
    }
    public void setAlertCount(Integer alertCount) {
        this.alertCount = alertCount;
    }
}
