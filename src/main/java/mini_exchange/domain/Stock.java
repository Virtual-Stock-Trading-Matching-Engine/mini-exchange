package mini_exchange.domain;

public class Stock {
    private String stockCode;
    private String stockName;
    private Integer basePrice;
    private Integer upperLimit;
    private Integer lowerLimit;
    private Integer currentPrice;
    private Integer openPrice;
    private Integer highPrice;
    private Integer lowPrice;
    private Integer accVolume;
    private Integer totalBidQty;
    private Integer totalAskQty;
    private Integer refPrice;
    private String tradeStatus;
    private String warningLevel;

    public String getStockCode() {
        return stockCode;
    }
    public void setStockCode(String stockCode) {
        this.stockCode = stockCode;
    }
    public String getStockName() {
        return stockName;
    }
    public void setStockName(String stockName) {
        this.stockName = stockName;
    }
    public Integer getBasePrice() {
        return basePrice;
    }
    public void setBasePrice(Integer basePrice) {
        this.basePrice = basePrice;
    }
    public Integer getUpperLimit() {
        return upperLimit;
    }
    public void setUpperLimit(Integer upperLimit) {
        this.upperLimit = upperLimit;
    }
    public Integer getLowerLimit() {
        return lowerLimit;
    }
    public void setLowerLimit(Integer lowerLimit) {
        this.lowerLimit = lowerLimit;
    }
    public Integer getCurrentPrice() {
        return currentPrice;
    }
    public void setCurrentPrice(Integer currentPrice) {
        this.currentPrice = currentPrice;
    }
    public Integer getOpenPrice() {
        return openPrice;
    }
    public void setOpenPrice(Integer openPrice) {
        this.openPrice = openPrice;
    }
    public Integer getHighPrice() {
        return highPrice;
    }
    public void setHighPrice(Integer highPrice) {
        this.highPrice = highPrice;
    }
    public Integer getLowPrice() {
        return lowPrice;
    }
    public void setLowPrice(Integer lowPrice) {
        this.lowPrice = lowPrice;
    }
    public Integer getAccVolume() {
        return accVolume;
    }
    public void setAccVolume(Integer accVolume) {
        this.accVolume = accVolume;
    }
    public Integer getTotalBidQty() {
        return totalBidQty;
    }
    public void setTotalBidQty(Integer totalBidQty) {
        this.totalBidQty = totalBidQty;
    }
    public Integer getTotalAskQty() {
        return totalAskQty;
    }
    public void setTotalAskQty(Integer totalAskQty) {
        this.totalAskQty = totalAskQty;
    }
    public Integer getRefPrice() {
        return refPrice;
    }
    public void setRefPrice(Integer refPrice) {
        this.refPrice = refPrice;
    }
    public String getTradeStatus() {
        return tradeStatus;
    }
    public void setTradeStatus(String tradeStatus) {
        this.tradeStatus = tradeStatus;
    }
    public String getWarningLevel() {
        return warningLevel;
    }
    public void setWarningLevel(String warningLevel) {
        this.warningLevel = warningLevel;
    }
}
