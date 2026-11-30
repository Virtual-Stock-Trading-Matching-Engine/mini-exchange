package mini_exchange.domain;

import java.util.List;

public class MarketSnapshot {
    private Stock stock;
    private List<Order.Book> orderBook;
    private List<Trade> recentTrades;

    public Stock getStock() {
        return stock;
    }
    public void setStock(Stock stock) {
        this.stock = stock;
    }
    public List<Order.Book> getOrderBook() {
        return orderBook;
    }
    public void setOrderBook(List<Order.Book> orderBook) {
        this.orderBook = orderBook;
    }
    public List<Trade> getRecentTrades() {
        return recentTrades;
    }
    public void setRecentTrades(List<Trade> recentTrades) {
        this.recentTrades = recentTrades;
    }
}
