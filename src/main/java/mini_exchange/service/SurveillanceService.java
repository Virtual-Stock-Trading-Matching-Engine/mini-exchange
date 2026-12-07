package mini_exchange.service;

import mini_exchange.domain.MarketSnapshot;
import mini_exchange.domain.Order;
import mini_exchange.domain.Stock;
import mini_exchange.domain.SurvAlert;
import mini_exchange.domain.Trade;
import mini_exchange.repository.JdbcMonitorRepository;
import mini_exchange.repository.JdbcTemplateStockRepository;
import mini_exchange.repository.JdbcTemplateSurvAlertRepository;
import org.springframework.jdbc.core.JdbcTemplate;

import java.sql.Date;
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
    private final JdbcTemplate jdbcTemplate;

    private static final DateTimeFormatter DT_INPUT_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    public SurveillanceService(JdbcTemplateSurvAlertRepository survAlertRepository,
                               JdbcTemplateStockRepository stockRepository,
                               JdbcMonitorRepository monitorRepository,
                               JdbcTemplate jdbcTemplate) {
        this.survAlertRepository = survAlertRepository;
        this.stockRepository = stockRepository;
        this.monitorRepository = monitorRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Stock> findAllStocks() {
        return stockRepository.findAll();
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
        try {
            jdbcTemplate.query("SELECT broker_code, broker_name FROM BROKER ORDER BY broker_code", rs -> {
                map.put(rs.getString("broker_code"), rs.getString("broker_name"));
            });
        } catch (Exception ignored) {
        }
        return map;
    }

    public List<SurvAlert> searchAlerts(String fromStr, String toStr, String stockCode,
                                        String alertType, String brokerCode, String accountNo) {
        LocalDateTime fromDt = parseDateTime(fromStr);
        LocalDateTime toDt = parseDateTime(toStr);

        Date fromDay = (fromDt != null) ? Date.valueOf(fromDt.toLocalDate()) : null;
        Date toDay = (toDt != null) ? Date.valueOf(toDt.toLocalDate()) : null;

        String cleanStock = isBlank(stockCode) ? null : stockCode.trim();
        String cleanType = isBlank(alertType) ? null : alertType.trim();
        String cleanBroker = isBlank(brokerCode) ? null : brokerCode.trim();
        String cleanAccount = isBlank(accountNo) ? null : accountNo.trim();

        List<SurvAlert> list = survAlertRepository.search(fromDay, toDay, cleanStock, cleanType, cleanBroker, cleanAccount);

        Timestamp fromTs = (fromDt != null) ? Timestamp.valueOf(fromDt) : null;
        Timestamp toTs = (toDt != null) ? Timestamp.valueOf(toDt) : null;

        return list.stream()
                .filter(a -> fromTs == null || (a.getDetectedAt() != null && !a.getDetectedAt().before(fromTs)))
                .filter(a -> toTs == null || (a.getDetectedAt() != null && !a.getDetectedAt().after(toTs)))
                .collect(Collectors.toList());
    }

    public Map<String, Long> countByAlertType(List<SurvAlert> alerts) {
        Map<String, Long> map = new LinkedHashMap<>();
        map.put("PRICE_JUMP", alerts.stream().filter(a -> "PRICE_JUMP".equals(a.getAlertType())).count());
        map.put("WASH_TRADE", alerts.stream().filter(a -> "WASH_TRADE".equals(a.getAlertType())).count());
        map.put("SPOOFING", alerts.stream().filter(a -> "SPOOFING".equals(a.getAlertType())).count());
        return map;
    }

    public List<StatItem> countByStock(List<SurvAlert> alerts, Map<String, String> stockNameMap) {
        Map<String, Long> grouped = alerts.stream()
                .filter(a -> a.getStockCode() != null)
                .collect(Collectors.groupingBy(
                        a -> stockNameMap.getOrDefault(a.getStockCode(), a.getStockCode()),
                        Collectors.counting()
                ));
        return grouped.entrySet().stream()
                .sorted((a, b) -> Long.compare(b.getValue(), a.getValue()))
                .map(e -> new StatItem(e.getKey(), e.getValue()))
                .collect(Collectors.toList());
    }

    public List<StatItem> countByBroker(List<SurvAlert> alerts, Map<String, String> brokerNameMap) {
        Map<String, Long> grouped = alerts.stream()
                .filter(a -> a.getBrokerCode() != null)
                .collect(Collectors.groupingBy(
                        a -> brokerNameMap.getOrDefault(a.getBrokerCode(), a.getBrokerCode()),
                        Collectors.counting()
                ));
        return grouped.entrySet().stream()
                .sorted((a, b) -> Long.compare(b.getValue(), a.getValue()))
                .map(e -> new StatItem(e.getKey(), e.getValue()))
                .collect(Collectors.toList());
    }

    public List<Stock> findWarningStocks(List<Stock> stocks) {
        return stocks.stream()
                .filter(s -> s.getWarningLevel() != null && !"NORMAL".equalsIgnoreCase(s.getWarningLevel()))
                .collect(Collectors.toList());
    }

    public Map<Integer, EvidenceDetail> buildEvidenceMap(List<SurvAlert> alerts) {
        Map<Integer, EvidenceDetail> result = new HashMap<>();
        for (SurvAlert alert : alerts) {
            Order refOrder = findOrder(alert.getStockCode(), alert.getRefOrderSeq());

            Trade refTrade = null;
            Order buyOrder = null;
            Order sellOrder = null;

            if (alert.getRefTradeId() != null && alert.getStockCode() != null) {
                MarketSnapshot snapshot = monitorRepository.findSnapshot(alert.getStockCode(), 200);
                if (snapshot != null && snapshot.getRecentTrades() != null) {
                    refTrade = snapshot.getRecentTrades().stream()
                            .filter(t -> Objects.equals(t.getTradeId(), alert.getRefTradeId()))
                            .findFirst()
                            .orElse(null);
                }
                if (refTrade != null) {
                    buyOrder = findOrder(alert.getStockCode(), refTrade.getBuyOrderSeq());
                    sellOrder = findOrder(alert.getStockCode(), refTrade.getSellOrderSeq());
                }
            }
            result.put(alert.getAlertId(), new EvidenceDetail(refOrder, refTrade, buyOrder, sellOrder));
        }
        return result;
    }

    private Order findOrder(String stockCode, Integer orderSeq) {
        if (stockCode == null || orderSeq == null) return null;
        String sql = "SELECT * FROM ORDERS WHERE stock_code = ? AND order_seq = ?";
        List<Order> list = jdbcTemplate.query(sql, (rs, rowNum) -> {
            Order o = new Order();
            o.setStockCode(rs.getString("stock_code"));
            o.setOrderSeq(rs.getInt("order_seq"));
            o.setBrokerCode(rs.getString("broker_code"));
            o.setAccountNo(rs.getString("account_no"));
            o.setSide(rs.getString("side"));
            o.setOrderType(rs.getString("order_type"));
            int p = rs.getInt("price");
            o.setPrice(rs.wasNull() ? null : p);
            o.setQty(rs.getInt("qty"));
            o.setRemainQty(rs.getInt("remain_qty"));
            o.setStatus(rs.getString("status"));
            o.setCreatedAt(rs.getTimestamp("created_at"));
            o.setCanceledAt(rs.getTimestamp("canceled_at"));
            return o;
        }, stockCode, orderSeq);
        return list.isEmpty() ? null : list.get(0);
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