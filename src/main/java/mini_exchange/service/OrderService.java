package mini_exchange.service;

import mini_exchange.domain.Order;
import mini_exchange.repository.JdbcOrderRepository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

public class OrderService {

    private final DataSource dataSource;
    private final JdbcOrderRepository orderRepository;

    public OrderService(DataSource dataSource, JdbcOrderRepository orderRepository) {
        this.dataSource = dataSource;
        this.orderRepository = orderRepository;
    }

    public Order.Result submitOrder(Order order) {
        validate(order);
        Connection conn = null;
        try {
            conn = dataSource.getConnection();
            conn.setAutoCommit(false);
            Order.Result result = orderRepository.submit(conn, order);
            conn.commit();
            return result;
        } catch (SQLException e) {
            rollback(conn);
            throw convert(e);
        } finally {
            close(conn);
        }
    }

    public Order.Result cancelOrder(String stockCode, String brokerCode, Integer orderSeq) {
        if (isBlank(stockCode) || isBlank(brokerCode) || orderSeq == null) {
            throw new IllegalArgumentException("종목, 회원사, 주문 순번을 모두 입력하세요.");
        }
        Connection conn = null;
        try {
            conn = dataSource.getConnection();
            conn.setAutoCommit(false);
            Order.Result result = orderRepository.cancel(conn, stockCode, brokerCode, orderSeq);
            conn.commit();
            return result;
        } catch (SQLException e) {
            rollback(conn);
            throw convert(e);
        } finally {
            close(conn);
        }
    }

    public void openMarket() {
        Connection conn = null;
        try {
            conn = dataSource.getConnection();
            conn.setAutoCommit(false);
            orderRepository.openMarket(conn);
            conn.commit();
        } catch (SQLException e) {
            rollback(conn);
            throw convert(e);
        } finally {
            close(conn);
        }
    }

    private void validate(Order order) {
        if (isBlank(order.getStockCode()) || isBlank(order.getBrokerCode()) || isBlank(order.getAccountNo())) {
            throw new IllegalArgumentException("종목, 회원사, 계좌번호를 모두 입력하세요.");
        }
        if (!"BUY".equals(order.getSide()) && !"SELL".equals(order.getSide())) {
            throw new IllegalArgumentException("매매 구분은 BUY 또는 SELL이어야 합니다.");
        }
        if (!"LIMIT".equals(order.getOrderType()) && !"MARKET".equals(order.getOrderType())) {
            throw new IllegalArgumentException("주문 유형은 LIMIT 또는 MARKET이어야 합니다.");
        }
        if (order.getQty() == null || order.getQty() <= 0) {
            throw new IllegalArgumentException("주문 수량은 1주 이상이어야 합니다.");
        }
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    private RuntimeException convert(SQLException e) {
        if (e.getErrorCode() >= 20000 && e.getErrorCode() <= 20999) {
            return new IllegalArgumentException(e.getMessage());
        }
        return new IllegalStateException(e);
    }

    private void rollback(Connection conn) {
        try {
            if (conn != null) {
                conn.rollback();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void close(Connection conn) {
        try {
            if (conn != null) {
                conn.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
