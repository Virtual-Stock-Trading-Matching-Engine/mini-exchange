package mini_exchange.domain;

import java.sql.Timestamp;

public class Trade {
    private Integer tradeId;
    private String stockCode;
    private Integer buyOrderSeq;
    private Integer sellOrderSeq;
    private Integer price;
    private Integer qty;
    private Timestamp tradedAt;

    public Integer getTradeId() {
        return tradeId;
    }
    public void setTradeId(Integer tradeId) {
        this.tradeId = tradeId;
    }
    public String getStockCode() {
        return stockCode;
    }
    public void setStockCode(String stockCode) {
        this.stockCode = stockCode;
    }
    public Integer getBuyOrderSeq() {
        return buyOrderSeq;
    }
    public void setBuyOrderSeq(Integer buyOrderSeq) {
        this.buyOrderSeq = buyOrderSeq;
    }
    public Integer getSellOrderSeq() {
        return sellOrderSeq;
    }
    public void setSellOrderSeq(Integer sellOrderSeq) {
        this.sellOrderSeq = sellOrderSeq;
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
    public Timestamp getTradedAt() {
        return tradedAt;
    }
    public void setTradedAt(Timestamp tradedAt) {
        this.tradedAt = tradedAt;
    }
}
