package mini_exchange.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "BROKER")
public class Broker {

    @Id
    @Column(name = "broker_code")
    private String brokerCode;

    @Column(name = "broker_name", nullable = false)
    private String brokerName;

    @Column(nullable = false)
    private String status;

    @Column(name = "alert_count", nullable = false)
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
