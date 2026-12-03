package mini_exchange.repository;

import mini_exchange.domain.User;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.util.List;
import java.util.Optional;

public class UserRepository {

    private final JdbcTemplate jdbcTemplate;

    public UserRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<User> userRowMapper = (rs, rowNum) -> {
        User user = new User();
        user.setUserId(rs.getInt("user_id"));
        user.setLoginId(rs.getString("login_id"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setName(rs.getString("name"));
        user.setRole(rs.getString("role"));
        user.setStatus(rs.getString("status"));
        user.setCreatedAt(rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toLocalDateTime() : null);
        user.setLastLoginAt(rs.getTimestamp("last_login_at") != null ? rs.getTimestamp("last_login_at").toLocalDateTime() : null);
        return user;
    };

    public List<User> findAll() {
        return jdbcTemplate.query("SELECT * FROM USERS ORDER BY user_id ASC", userRowMapper);
    }

    public Optional<User> findById(Integer userId) {
        List<User> results = jdbcTemplate.query("SELECT * FROM USERS WHERE user_id = ?", userRowMapper, userId);
        return results.stream().findFirst();
    }

    public Optional<User> findByLoginId(String loginId) {
        List<User> results = jdbcTemplate.query("SELECT * FROM USERS WHERE login_id = ?", userRowMapper, loginId);
        return results.stream().findFirst();
    }

    public void save(User user) {
        String sql = "INSERT INTO USERS (user_id, login_id, password_hash, name, role, status, created_at) " +
                "VALUES (SEQ_USER.NEXTVAL, ?, ?, ?, ?, 'ACTIVE', SYSTIMESTAMP)";
        jdbcTemplate.update(sql, user.getLoginId(), user.getPasswordHash(), user.getName(), user.getRole());
    }

    public void updateRole(Integer userId, String newRole) {
        jdbcTemplate.update("UPDATE USERS SET role = ? WHERE user_id = ?", newRole, userId);
    }

    public void updateStatus(Integer userId, String newStatus) {
        jdbcTemplate.update("UPDATE USERS SET status = ? WHERE user_id = ?", newStatus, userId);
    }

    public void updateLastLoginAt(Integer userId) {
        jdbcTemplate.update("UPDATE USERS SET last_login_at = SYSTIMESTAMP WHERE user_id = ?", userId);
    }
}