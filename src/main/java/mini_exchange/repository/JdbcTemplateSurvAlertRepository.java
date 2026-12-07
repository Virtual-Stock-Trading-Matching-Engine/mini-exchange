package mini_exchange.repository;

import mini_exchange.domain.SurvAlert;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import javax.sql.DataSource;
import java.util.ArrayList;
import java.util.List;

public class JdbcTemplateSurvAlertRepository {
    private final JdbcTemplate jdbcTemplate;

    private static final String FROM_ALERT =
            " from SURV_ALERT a " +
            "join ORDERS o on o.stock_code = a.stock_code and o.order_seq = a.ref_order_seq";

    public JdbcTemplateSurvAlertRepository(DataSource dataSource) {
        jdbcTemplate = new JdbcTemplate(dataSource);
    }

    public List<SurvAlert> search(SurvAlert.Search search) {
        List<Object> params = new ArrayList<>();
        String sql = "select a.*, o.broker_code, o.account_no" + FROM_ALERT +
                where(search, params) +
                " order by a.alert_id desc";
        return jdbcTemplate.query(sql, survAlertRowMapper(), params.toArray());
    }

    public List<SurvAlert.Count> countByType(SurvAlert.Search search) {
        List<Object> params = new ArrayList<>();
        String sql = "select a.alert_type, count(*) as alert_cnt" + FROM_ALERT +
                where(search, params) +
                " group by a.alert_type";
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            SurvAlert.Count count = new SurvAlert.Count();
            count.setAlertType(rs.getString("alert_type"));
            count.setAlertCnt(rs.getInt("alert_cnt"));
            return count;
        }, params.toArray());
    }

    public List<SurvAlert.Count> countByStock(SurvAlert.Search search) {
        List<Object> params = new ArrayList<>();
        String sql = "select a.stock_code, count(*) as alert_cnt" + FROM_ALERT +
                where(search, params) +
                " group by a.stock_code" +
                " order by alert_cnt desc, a.stock_code";
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            SurvAlert.Count count = new SurvAlert.Count();
            count.setStockCode(rs.getString("stock_code"));
            count.setAlertCnt(rs.getInt("alert_cnt"));
            return count;
        }, params.toArray());
    }

    public List<SurvAlert.Count> countByBroker(SurvAlert.Search search) {
        List<Object> params = new ArrayList<>();
        String sql = "select o.broker_code, count(*) as alert_cnt" + FROM_ALERT +
                where(search, params) +
                " group by o.broker_code" +
                " order by alert_cnt desc, o.broker_code";
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            SurvAlert.Count count = new SurvAlert.Count();
            count.setBrokerCode(rs.getString("broker_code"));
            count.setAlertCnt(rs.getInt("alert_cnt"));
            return count;
        }, params.toArray());
    }

    private String where(SurvAlert.Search search, List<Object> params) {
        StringBuilder sql = new StringBuilder(" where 1 = 1");
        if (search.getFrom() != null) {
            sql.append(" and a.detected_at >= ?");
            params.add(search.getFrom());
        }
        if (search.getTo() != null) {
            sql.append(" and a.detected_at < ?");
            params.add(search.getTo());
        }
        if (hasText(search.getStockCode())) {
            sql.append(" and a.stock_code = ?");
            params.add(search.getStockCode());
        }
        if (hasText(search.getAlertType())) {
            sql.append(" and a.alert_type = ?");
            params.add(search.getAlertType());
        }
        if (hasText(search.getBrokerCode())) {
            sql.append(" and o.broker_code = ?");
            params.add(search.getBrokerCode());
        }
        if (hasText(search.getAccountNo())) {
            sql.append(" and o.account_no = ?");
            params.add(search.getAccountNo());
        }
        return sql.toString();
    }

    private boolean hasText(String value) {
        return value != null && !value.equals("");
    }

    private RowMapper<SurvAlert> survAlertRowMapper() {
        return (rs, rowNum) -> {
            SurvAlert alert = new SurvAlert();
            alert.setAlertId(rs.getInt("alert_id"));
            alert.setStockCode(rs.getString("stock_code"));
            alert.setRefOrderSeq(rs.getInt("ref_order_seq"));
            int refTradeId = rs.getInt("ref_trade_id");
            alert.setRefTradeId(rs.wasNull() ? null : refTradeId);
            alert.setAlertType(rs.getString("alert_type"));
            alert.setDetail(rs.getString("detail"));
            alert.setDetectedAt(rs.getTimestamp("detected_at"));
            alert.setBrokerCode(rs.getString("broker_code"));
            alert.setAccountNo(rs.getString("account_no"));
            return alert;
        };
    }
}
