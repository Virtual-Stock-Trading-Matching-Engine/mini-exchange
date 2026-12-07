package mini_exchange.service;

import mini_exchange.domain.Broker;
import mini_exchange.domain.Order;
import mini_exchange.domain.Stock;
import mini_exchange.domain.SurvAlert;
import mini_exchange.domain.Trade;
import mini_exchange.repository.JdbcMonitorRepository;
import mini_exchange.repository.JdbcTemplateStockRepository;
import mini_exchange.repository.JdbcTemplateSurvAlertRepository;
import mini_exchange.repository.JpaBrokerRepository;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

public class SurveillanceService {

    private final JdbcTemplateSurvAlertRepository survAlertRepository;
    private final JdbcTemplateStockRepository stockRepository;
    private final JdbcMonitorRepository monitorRepository;
    private final JpaBrokerRepository brokerRepository;

    private static final DateTimeFormatter DT_INPUT_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    public SurveillanceService(JdbcTemplateSurvAlertRepository survAlertRepository,
                               JdbcTemplateStockRepository stockRepository,
                               JdbcMonitorRepository monitorRepository,
                               JpaBrokerRepository brokerRepository) {
        this.survAlertRepository = survAlertRepository;
        this.stockRepository = stockRepository;
        this.monitorRepository = monitorRepository;
        this.brokerRepository = brokerRepository;
    }

    public List<Stock> findAllStocks() {
        return stockRepository.findAllBasic();
    }

    public Map<String, String> getStockNameMap(List<Stock> stocks) {
        Map<String, String> map = new HashMap<>();
        for (Stock s : stocks) {
            map.put(s.getStockCode(), s.getStockName());
        }
        return map;
    }

    public Map<String, String> getBrokerNameMap() {
        Map<String, String> map = new LinkedHashMap<>();
        for (Broker b : brokerRepository.findAll()) {
            map.put(b.getBrokerCode(), b.getBrokerName());
        }
        return map;
    }

    public SurvAlert.Search makeSearch(String fromStr, String toStr, String stockCode,
                                       String alertType, String brokerCode, String accountNo) {
        SurvAlert.Search search = new SurvAlert.Search();
        LocalDateTime fromDt = parseDateTime(fromStr);
        LocalDateTime toDt = parseDateTime(toStr);
        if (fromDt != null) {
            search.setFrom(Timestamp.valueOf(fromDt));
        }
        if (toDt != null) {
            search.setTo(Timestamp.valueOf(toDt.plusMinutes(1)));
        }
        search.setStockCode(isBlank(stockCode) ? null : stockCode.trim());
        search.setAlertType(isBlank(alertType) ? null : alertType.trim());
        search.setBrokerCode(isBlank(brokerCode) ? null : brokerCode.trim());
        search.setAccountNo(isBlank(accountNo) ? null : accountNo.trim());
        return search;
    }

    public List<SurvAlert> searchAlerts(SurvAlert.Search search) {
        return survAlertRepository.search(search);
    }

    public Map<String, Long> countByAlertType(SurvAlert.Search search) {
        Map<String, Long> map = new LinkedHashMap<>();
        map.put("PRICE_JUMP", 0L);
        map.put("WASH_TRADE", 0L);
        map.put("SPOOFING", 0L);
        for (SurvAlert.Count c : survAlertRepository.countByType(search)) {
            map.put(c.getAlertType(), (long) c.getAlertCnt());
        }
        return map;
    }

    public List<StatItem> countByStock(SurvAlert.Search search, Map<String, String> stockNameMap) {
        List<StatItem> list = new ArrayList<>();
        for (SurvAlert.Count c : survAlertRepository.countByStock(search)) {
            String name = stockNameMap.getOrDefault(c.getStockCode(), c.getStockCode());
            list.add(new StatItem(name, c.getAlertCnt()));
        }
        return list;
    }

    public List<StatItem> countByBroker(SurvAlert.Search search, Map<String, String> brokerNameMap) {
        List<StatItem> list = new ArrayList<>();
        for (SurvAlert.Count c : survAlertRepository.countByBroker(search)) {
            String name = brokerNameMap.getOrDefault(c.getBrokerCode(), c.getBrokerCode());
            list.add(new StatItem(name, c.getAlertCnt()));
        }
        return list;
    }

    public List<Stock> findWarningStocks(List<Stock> stocks) {
        return stocks.stream()
                .filter(s -> s.getWarningLevel() != null && !"NONE".equalsIgnoreCase(s.getWarningLevel()))
                .collect(Collectors.toList());
    }

    public Map<Integer, EvidenceDetail> buildEvidenceMap(List<SurvAlert> alerts) {
        Map<Integer, EvidenceDetail> result = new HashMap<>();
        for (SurvAlert alert : alerts) {
            Order refOrder = monitorRepository.findOrder(alert.getStockCode(), alert.getRefOrderSeq());

            Trade refTrade = null;
            Order buyOrder = null;
            Order sellOrder = null;

            if (alert.getRefTradeId() != null) {
                refTrade = monitorRepository.findTrade(alert.getStockCode(), alert.getRefTradeId());
                if (refTrade != null) {
                    buyOrder = monitorRepository.findOrder(alert.getStockCode(), refTrade.getBuyOrderSeq());
                    sellOrder = monitorRepository.findOrder(alert.getStockCode(), refTrade.getSellOrderSeq());
                }
            }
            result.put(alert.getAlertId(), new EvidenceDetail(refOrder, refTrade, buyOrder, sellOrder));
        }
        return result;
    }

    private LocalDateTime parseDateTime(String raw) {
        if (isBlank(raw)) return null;
        try {
            return LocalDateTime.parse(raw.trim(), DT_INPUT_FMT);
        } catch (Exception e) {
            try {
                return LocalDate.parse(raw.trim()).atStartOfDay();
            } catch (Exception e2) {
                return null;
            }
        }
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    public static class StatItem {
        private final String name;
        private final long count;

        public StatItem(String name, long count) {
            this.name = name;
            this.count = count;
        }

        public String getName() { return name; }
        public long getCount() { return count; }
    }

    public static class EvidenceDetail {
        private final Order refOrder;
        private final Trade refTrade;
        private final Order buyOrder;
        private final Order sellOrder;

        public EvidenceDetail(Order refOrder, Trade refTrade, Order buyOrder, Order sellOrder) {
            this.refOrder = refOrder;
            this.refTrade = refTrade;
            this.buyOrder = buyOrder;
            this.sellOrder = sellOrder;
        }

        public Order getRefOrder() { return refOrder; }
        public Trade getRefTrade() { return refTrade; }
        public Order getBuyOrder() { return buyOrder; }
        public Order getSellOrder() { return sellOrder; }
    }
}