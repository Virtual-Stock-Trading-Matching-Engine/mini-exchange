package mini_exchange.repository;

import mini_exchange.domain.Order;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Types;

public class JdbcOrderRepository {

    public Order.Result submit(Connection conn, Order order) throws SQLException {
        return processOrder(conn, "NEW", order.getStockCode(), order.getBrokerCode(), order.getAccountNo(),
                order.getSide(), order.getOrderType(), order.getPrice(), order.getQty(), null);
    }

    public Order.Result cancel(Connection conn, String stockCode, String brokerCode, Integer orderSeq) throws SQLException {
        return processOrder(conn, "CANCEL", stockCode, brokerCode, null,
                null, null, null, null, orderSeq);
    }

    public void openMarket(Connection conn) throws SQLException {
        CallableStatement cstmt = null;
        try {
            cstmt = conn.prepareCall("{call PKG_EXCHANGE.SP_OPEN_MARKET}");
            cstmt.execute();
        } finally {
            close(cstmt);
        }
    }

    private Order.Result processOrder(Connection conn, String action, String stockCode, String brokerCode,
                                      String accountNo, String side, String orderType, Integer price,
                                      Integer qty, Integer orderSeq) throws SQLException {
        String sql = "{call PKG_EXCHANGE.SP_PROCESS_ORDER(?,?,?,?,?,?,?,?,?,?,?,?,?,?)}";
        CallableStatement cstmt = null;
        try {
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
        } finally {
            close(cstmt);
        }
    }

    private void setInteger(CallableStatement cstmt, int index, Integer value) throws SQLException {
        if (value == null) {
            cstmt.setNull(index, Types.INTEGER);
        } else {
            cstmt.setInt(index, value);
        }
    }

    private void close(CallableStatement cstmt) {
        try {
            if (cstmt != null) {
                cstmt.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
