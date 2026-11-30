package mini_exchange.repository;

import mini_exchange.domain.MarketSnapshot;
import mini_exchange.domain.Order;
import mini_exchange.domain.Stock;
import mini_exchange.domain.Trade;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class JdbcMonitorRepository {
    private final DataSource dataSource;

    public JdbcMonitorRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public MarketSnapshot findSnapshot(String stockCode, int tradeLimit) {
        Connection conn = null;
        try {
            conn = dataSource.getConnection();
            conn.setAutoCommit(false);
            conn.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);

            MarketSnapshot snapshot = new MarketSnapshot();
            snapshot.setStock(findStock(conn, stockCode));
            snapshot.setOrderBook(findOrderBook(conn, stockCode));
            snapshot.setRecentTrades(findRecentTrades(conn, stockCode, tradeLimit));
            conn.commit();
            return snapshot;
        } catch (SQLException e) {
            try {
                if (conn != null) {
                    conn.rollback();
                }
            } catch (SQLException e2) {
                e2.printStackTrace();
            }
            throw new IllegalStateException(e);
        } finally {
            try {
                if (conn != null) {
                    conn.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    private Stock findStock(Connection conn, String stockCode) throws SQLException {
        String sql = "select * from STOCK where stock_code = ?";
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, stockCode);
            rs = pstmt.executeQuery();
            if (!rs.next()) {
                return null;
            }
            Stock stock = new Stock();
            stock.setStockCode(rs.getString("stock_code"));
            stock.setStockName(rs.getString("stock_name"));
            stock.setBasePrice(rs.getInt("base_price"));
            stock.setUpperLimit(rs.getInt("upper_limit"));
            stock.setLowerLimit(rs.getInt("lower_limit"));
            stock.setCurrentPrice(rs.getInt("current_price"));
            stock.setOpenPrice(getInteger(rs, "open_price"));
            stock.setHighPrice(getInteger(rs, "high_price"));
            stock.setLowPrice(getInteger(rs, "low_price"));
            stock.setAccVolume(rs.getInt("acc_volume"));
            stock.setTotalBidQty(rs.getInt("total_bid_qty"));
            stock.setTotalAskQty(rs.getInt("total_ask_qty"));
            stock.setRefPrice(getInteger(rs, "ref_price"));
            stock.setTradeStatus(rs.getString("trade_status"));
            stock.setWarningLevel(rs.getString("warning_level"));
            return stock;
        } finally {
            close(pstmt, rs);
        }
    }

    private List<Order.Book> findOrderBook(Connection conn, String stockCode) throws SQLException {
        String sql = "select * from V_ORDER_BOOK where stock_code = ? order by price desc";
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, stockCode);
            rs = pstmt.executeQuery();
            List<Order.Book> orderBook = new ArrayList<>();
            while (rs.next()) {
                Order.Book book = new Order.Book();
                book.setStockCode(rs.getString("stock_code"));
                book.setSide(rs.getString("side"));
                book.setPrice(rs.getInt("price"));
                book.setQty(rs.getInt("qty"));
                book.setOrderCnt(rs.getInt("order_cnt"));
                orderBook.add(book);
            }
            return orderBook;
        } finally {
            close(pstmt, rs);
        }
    }

    private List<Trade> findRecentTrades(Connection conn, String stockCode, int limit) throws SQLException {
        String sql = "select * from (select * from TRADE where stock_code = ? order by trade_id desc) " +
                "where rownum <= ?";
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, stockCode);
            pstmt.setInt(2, limit);
            rs = pstmt.executeQuery();
            List<Trade> trades = new ArrayList<>();
            while (rs.next()) {
                Trade trade = new Trade();
                trade.setTradeId(rs.getInt("trade_id"));
                trade.setStockCode(rs.getString("stock_code"));
                trade.setBuyOrderSeq(rs.getInt("buy_order_seq"));
                trade.setSellOrderSeq(rs.getInt("sell_order_seq"));
                trade.setPrice(rs.getInt("price"));
                trade.setQty(rs.getInt("qty"));
                trade.setTradedAt(rs.getTimestamp("traded_at"));
                trades.add(trade);
            }
            return trades;
        } finally {
            close(pstmt, rs);
        }
    }

    private Integer getInteger(ResultSet rs, String column) throws SQLException {
        int value = rs.getInt(column);
        return rs.wasNull() ? null : value;
    }

    private void close(PreparedStatement pstmt, ResultSet rs) {
        try {
            if (rs != null) {
                rs.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        try {
            if (pstmt != null) {
                pstmt.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
