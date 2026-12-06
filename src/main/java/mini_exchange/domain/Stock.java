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

    // 집계, 순위 분석
    private Integer tradeCount;
    private Long tradingValue;
    private Double avgTradePrice;
    private Long marketAvgTradingValue;
    private Boolean aboveMarketAvg;
    private Double changeRate;
    private Double popularityScore;
    private Integer popularityRank;
    private Integer tradingValueRank;
    private Integer volumeRank;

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
    public Integer getTradeCount() {
        return tradeCount;
    }
    public void setTradeCount(Integer tradeCount) {
        this.tradeCount = tradeCount;
    }
    public Long getTradingValue() {
        return tradingValue;
    }
    public void setTradingValue(Long tradingValue) {
        this.tradingValue = tradingValue;
    }
    public Double getAvgTradePrice() {
        return avgTradePrice;
    }
    public void setAvgTradePrice(Double avgTradePrice) {
        this.avgTradePrice = avgTradePrice;
    }
    public Long getMarketAvgTradingValue() {
        return marketAvgTradingValue;
    }
    public void setMarketAvgTradingValue(Long marketAvgTradingValue) {
        this.marketAvgTradingValue = marketAvgTradingValue;
    }
    public Boolean getAboveMarketAvg() {
        return aboveMarketAvg;
    }
    public void setAboveMarketAvg(Boolean aboveMarketAvg) {
        this.aboveMarketAvg = aboveMarketAvg;
    }
    public Double getChangeRate() {
        return changeRate;
    }
    public void setChangeRate(Double changeRate) {
        this.changeRate = changeRate;
    }
    public Double getPopularityScore() {
        return popularityScore;
    }
    public void setPopularityScore(Double popularityScore) {
        this.popularityScore = popularityScore;
    }
    public Integer getPopularityRank() {
        return popularityRank;
    }
    public void setPopularityRank(Integer popularityRank) {
        this.popularityRank = popularityRank;
    }
    public Integer getTradingValueRank() {
        return tradingValueRank;
    }
    public void setTradingValueRank(Integer tradingValueRank) {
        this.tradingValueRank = tradingValueRank;
    }
    public Integer getVolumeRank() {
        return volumeRank;
    }
    public void setVolumeRank(Integer volumeRank) {
        this.volumeRank = volumeRank;
    }
}