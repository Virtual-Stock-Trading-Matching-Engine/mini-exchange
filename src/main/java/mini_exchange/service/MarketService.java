package mini_exchange.service;

import mini_exchange.domain.MarketSnapshot;
import mini_exchange.domain.Order;
import mini_exchange.domain.Stock;
import mini_exchange.repository.JdbcMonitorRepository;
import mini_exchange.repository.JdbcTemplateStockRepository;

import java.util.List;

public class MarketService {

    private final JdbcTemplateStockRepository stockRepository;
    private final JdbcMonitorRepository monitorRepository;

    public MarketService(JdbcTemplateStockRepository stockRepository,
                         JdbcMonitorRepository monitorRepository) {
        this.stockRepository = stockRepository;
        this.monitorRepository = monitorRepository;
    }

    public List<Stock> findAllStocks() {
        return stockRepository.findAll();
    }

    public MarketSnapshot getMarketSnapshot(String stockCode, int tradeLimit) {
        MarketSnapshot snapshot = monitorRepository.findSnapshot(stockCode, tradeLimit);
        if (snapshot == null || snapshot.getStock() == null) {
            throw new IllegalArgumentException("존재하지 않는 종목입니다: " + stockCode);
        }
        return snapshot;
    }

    public List<Order.Book> getAskOrders(List<Order.Book> orderBook, int levels) {
        List<Order.Book> asks = orderBook.stream()
                .filter(book -> "SELL".equals(book.getSide()))
                .toList();
        return asks.subList(Math.max(0, asks.size() - levels), asks.size());
    }

    public List<Order.Book> getBidOrders(List<Order.Book> orderBook, int levels) {
        return orderBook.stream()
                .filter(book -> "BUY".equals(book.getSide()))
                .limit(levels)
                .toList();
    }
}