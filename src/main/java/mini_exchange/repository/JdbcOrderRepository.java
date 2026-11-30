package mini_exchange.repository;

import mini_exchange.domain.Order;
import org.springframework.jdbc.datasource.DataSourceUtils;

import javax.sql.DataSource;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Types;

public class JdbcOrderRepository {
    private final DataSource dataSource;

    public JdbcOrderRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public Order.Result submit(Order order) {
        return processOrder("NEW", order.getStockCode(), order.getBrokerCode(), order.getAccountNo(),
                order.getSide(), order.getOrderType(), order.getPrice(), order.getQty(), null);
    }

    public Order.Result cancel(String stockCode, String brokerCode, Integer orderSeq) {
        return processOrder("CANCEL", stockCode, brokerCode, null,
                null, null, null, null, orderSeq);
    }

    public void openMarket() {
        Connection conn = null;
        CallableStatement cstmt = null;
        try {
            conn = getConnection();
            cstmt = conn.prepareCall("{call PKG_EXCHANGE.SP_OPEN_MARKET}");
            cstmt.execute();
        } catch (SQLException e) {
            throw convert(e);
        } finally {
            close(conn, cstmt);
        }
    }

    private Order.Result processOrder(String action, String stockCode, String brokerCode, String accountNo,
                                      String side, String orderType, Integer price, Integer qty,
                                      Integer orderSeq) {
        String sql = "{call PKG_EXCHANGE.SP_PROCESS_ORDER(?,?,?,?,?,?,?,?,?,?,?,?,?,?)}";
        Connection conn = null;
        CallableStatement cstmt = null;
        try {
            conn = getConnection();
            cstmt = conn.prepareCall(sql);
            cstmt.setString(1, action);
            cstmt.setString(2, stockCode);
            cstmt.setString(3, brokerCode);
            cstmt.setString(4, accountNo);
            cstmt.setString(5, side);
            cstmt.setString(6, orderType);
            setInteger(cstmt, 7, price);
            setInteger(cstmt, 8, qty);
            setInteger(cstmt, 9, orderSeq);
            cstmt.registerOutParameter(9, Types.INTEGER);
            cstmt.registerOutParameter(10, Types.INTEGER);
            cstmt.registerOutParameter(11, Types.INTEGER);
            cstmt.registerOutParameter(12, Types.DOUBLE);
            cstmt.registerOutParameter(13, Types.INTEGER);
            cstmt.registerOutParameter(14, Types.VARCHAR);
            cstmt.execute();

            Order.Result result = new Order.Result();
            result.setOrderSeq(cstmt.getInt(9));
            result.setTradeCnt(cstmt.getInt(10));
            result.setFilledQty(cstmt.getInt(11));
            double avgPrice = cstmt.getDouble(12);
            result.setAvgPrice(cstmt.wasNull() ? null : avgPrice);
            result.setAlertCnt(cstmt.getInt(13));
            result.setWarningLevel(cstmt.getString(14));
            return result;
        } catch (SQLException e) {
            throw convert(e);
        } finally {
            close(conn, cstmt);
        }
    }

    private void setInteger(CallableStatement cstmt, int index, Integer value) throws SQLException {
        if (value == null) {
            cstmt.setNull(index, Types.INTEGER);
        } else {
            cstmt.setInt(index, value);
        }
    }

    private RuntimeException convert(SQLException e) {
        if (e.getErrorCode() >= 20000 && e.getErrorCode() <= 20999) {
            return new IllegalArgumentException(e.getMessage());
        }
        return new IllegalStateException(e);
    }

    private Connection getConnection() {
        return DataSourceUtils.getConnection(dataSource);
    }

    private void close(Connection conn, CallableStatement cstmt) {
        try {
            if (cstmt != null) {
                cstmt.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        if (conn != null) {
            DataSourceUtils.releaseConnection(conn, dataSource);
        }
    }
}
