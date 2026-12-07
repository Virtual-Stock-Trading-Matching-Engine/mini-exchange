package mini_exchange.repository;

import mini_exchange.domain.Stock;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import javax.sql.DataSource;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class JdbcTemplateStockRepository {
    private final JdbcTemplate jdbcTemplate;

    private static final String STOCK_ANALYTICS_CTE = """
            WITH trade_agg AS (
                SELECT stock_code,
                       COUNT(*) AS trade_cnt,
                       NVL(SUM(CAST(price AS NUMBER(19)) * qty), 0) AS trading_value,
                       NVL(ROUND(AVG(price), 2), 0) AS avg_trade_price
                FROM TRADE
                WHERE traded_at >= TRUNC(SYSDATE)
                GROUP BY stock_code
            ),
            book_agg AS (
                SELECT stock_code,
                       NVL(SUM(qty), 0) AS total_book_qty,
                       NVL(SUM(order_cnt), 0) AS total_book_cnt
                FROM V_ORDER_BOOK
                GROUP BY stock_code
            ),
            stock_metrics AS (
                SELECT s.stock_code,
                       s.stock_name,
                       s.base_price,
                       s.upper_limit,
                       s.lower_limit,
                       s.current_price,
                       s.open_price,
                       s.high_price,
                       s.low_price,
                       s.acc_volume,
                       s.total_bid_qty,
                       s.total_ask_qty,
                       s.ref_price,
                       s.trade_status,
                       s.warning_level,
                       NVL(ta.trade_cnt, 0) AS trade_cnt,
                       NVL(ta.trading_value, 0) AS trading_value,
                       NVL(ta.avg_trade_price, 0) AS avg_trade_price,
                       CASE
                           WHEN s.base_price > 0 THEN ROUND((s.current_price - s.base_price) * 100.0 / s.base_price, 2)
                           ELSE 0
                       END AS change_rate,
                       ROUND(
                           (NVL(ta.trading_value, 0) / 10000.0) * 0.45
                           + NVL(s.acc_volume, 0) * 0.25
                           + NVL(ta.trade_cnt, 0) * 15.0
                           + NVL(ba.total_book_qty, 0) * 0.15
                           + ABS(CASE WHEN s.base_price > 0 THEN (s.current_price - s.base_price) * 100.0 / s.base_price ELSE 0 END) * 20.0
                       , 2) AS popularity_score
                FROM STOCK s
                LEFT JOIN trade_agg ta ON s.stock_code = ta.stock_code
                LEFT JOIN book_agg ba ON s.stock_code = ba.stock_code
            ),
            market_summary AS (
                SELECT sm.*,
                       NVL(ROUND(AVG(sm.trading_value) OVER (), 0), 0) AS market_avg_trading_value,
                       NVL(ROUND(AVG(sm.acc_volume) OVER (), 0), 0) AS market_avg_volume,
                       RANK() OVER (ORDER BY sm.popularity_score DESC, sm.trading_value DESC, sm.stock_code ASC) AS popularity_rank,
                       RANK() OVER (ORDER BY sm.trading_value DESC, sm.acc_volume DESC, sm.stock_code ASC) AS trading_value_rank,
                       RANK() OVER (ORDER BY sm.acc_volume DESC, sm.trading_value DESC, sm.stock_code ASC) AS volume_rank
                FROM stock_metrics sm
            )
            SELECT ms.*,
                   CASE
                       WHEN ms.market_avg_trading_value > 0
                            AND ms.trading_value > ms.market_avg_trading_value
                            AND ms.acc_volume > ms.market_avg_volume THEN 1
                       WHEN ms.market_avg_trading_value = 0
                            AND ms.market_avg_volume > 0
                            AND ms.acc_volume > ms.market_avg_volume THEN 1
                       ELSE 0
                   END AS above_market_avg
            FROM market_summary ms
            """;

    public JdbcTemplateStockRepository(DataSource dataSource) {
        jdbcTemplate = new JdbcTemplate(dataSource);
    }

    public List<Stock> findAll() {
        String sql = STOCK_ANALYTICS_CTE + " ORDER BY ms.stock_code ASC";
        return jdbcTemplate.query(sql, stockRowMapper());
    }

    public List<Stock> findAllBasic() {
        String sql = "SELECT * FROM STOCK ORDER BY stock_code";
        return jdbcTemplate.query(sql, (rs, rowNum) -> mapBasic(rs));
    }

    public Optional<Stock> findByCode(String stockCode) {
        String sql = STOCK_ANALYTICS_CTE + " WHERE ms.stock_code = ?";
        List<Stock> result = jdbcTemplate.query(sql, stockRowMapper(), stockCode);
        return result.stream().findAny();
    }

    private Stock mapBasic(ResultSet rs) throws SQLException {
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
    }

    private RowMapper<Stock> stockRowMapper() {
        return (rs, rowNum) -> {
            Stock stock = mapBasic(rs);

            stock.setTradeCount(rs.getInt("trade_cnt"));
            stock.setTradingValue(rs.getLong("trading_value"));
            stock.setAvgTradePrice(rs.getDouble("avg_trade_price"));
            stock.setMarketAvgTradingValue(rs.getLong("market_avg_trading_value"));
            stock.setAboveMarketAvg(rs.getInt("above_market_avg") == 1);
            stock.setChangeRate(rs.getDouble("change_rate"));
            stock.setPopularityScore(rs.getDouble("popularity_score"));
            stock.setPopularityRank(rs.getInt("popularity_rank"));
            stock.setTradingValueRank(rs.getInt("trading_value_rank"));
            stock.setVolumeRank(rs.getInt("volume_rank"));
            return stock;
        };
    }

    private Integer getInteger(ResultSet rs, String column) throws SQLException {
        int value = rs.getInt(column);
        return rs.wasNull() ? null : value;
    }
}