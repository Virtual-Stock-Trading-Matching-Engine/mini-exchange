package mini_exchange.repository;

import mini_exchange.domain.SurvAlert;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import javax.sql.DataSource;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

public class JdbcTemplateSurvAlertRepository {
    private final JdbcTemplate jdbcTemplate;

    public JdbcTemplateSurvAlertRepository(DataSource dataSource) {
        jdbcTemplate = new JdbcTemplate(dataSource);
    }

    public List<SurvAlert> search(Date fromDay, Date toDay, String stockCode, String alertType,
                                  String brokerCode, String accountNo) {
        StringBuilder sql = new StringBuilder(
                "select a.*, o.broker_code, o.account_no " +
                "from SURV_ALERT a " +
                "join ORDERS o on o.stock_code = a.stock_code and o.order_seq = a.ref_order_seq " +
                "where 1 = 1");
        List<Object> params = new ArrayList<>();
        if (fromDay != null) {
            sql.append(" and a.detected_at >= ?");
            params.add(fromDay);
        }
        if (toDay != null) {
            sql.append(" and a.detected_at < ? + 1");
            params.add(toDay);
        }
        if (hasText(stockCode)) {
            sql.append(" and a.stock_code = ?");
            params.add(stockCode);
        }
        if (hasText(alertType)) {
            sql.append(" and a.alert_type = ?");
            params.add(alertType);
        }
        if (hasText(brokerCode)) {
            sql.append(" and o.broker_code = ?");
            params.add(brokerCode);
        }
        if (hasText(accountNo)) {
            sql.append(" and o.account_no = ?");
            params.add(accountNo);
        }
        sql.append(" order by a.alert_id desc");
        return jdbcTemplate.query(sql.toString(), survAlertRowMapper(), params.toArray());
    }

    public List<SurvAlert.Count> countByStockAndType(Date day) {
        String sql = "select stock_code, alert_type, count(*) as alert_cnt " +
                "from SURV_ALERT " +
                "where detected_at >= ? and detected_at < ? + 1 " +
                "group by stock_code, alert_type " +
                "order by stock_code, alert_type";
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            SurvAlert.Count count = new SurvAlert.Count();
            count.setStockCode(rs.getString("stock_code"));
            count.setAlertType(rs.getString("alert_type"));
            count.setAlertCnt(rs.getInt("alert_cnt"));
            return count;
        }, day, day);
    }

    public List<SurvAlert.Count> countByBroker(Date day) {
        String sql = "select o.broker_code, count(*) as alert_cnt " +
                "from SURV_ALERT a " +
                "join ORDERS o on o.stock_code = a.stock_code and o.order_seq = a.ref_order_seq " +
                "where a.detected_at >= ? and a.detected_at < ? + 1 " +
                "group by o.broker_code " +
                "order by o.broker_code";
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            SurvAlert.Count count = new SurvAlert.Count();
            count.setBrokerCode(rs.getString("broker_code"));
            count.setAlertCnt(rs.getInt("alert_cnt"));
            return count;
        }, day, day);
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
