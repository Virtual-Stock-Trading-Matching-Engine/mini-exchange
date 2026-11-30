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

    public JdbcTemplateStockRepository(DataSource dataSource) {
        jdbcTemplate = new JdbcTemplate(dataSource);
    }

    public List<Stock> findAll() {
        return jdbcTemplate.query("select * from STOCK order by stock_code", stockRowMapper());
    }

    public Optional<Stock> findByCode(String stockCode) {
        List<Stock> result = jdbcTemplate.query("select * from STOCK where stock_code = ?",
                stockRowMapper(), stockCode);
        return result.stream().findAny();
    }

    private RowMapper<Stock> stockRowMapper() {
        return (rs, rowNum) -> {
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
        };
    }

    private Integer getInteger(ResultSet rs, String column) throws SQLException {
        int value = rs.getInt(column);
        return rs.wasNull() ? null : value;
    }
}
