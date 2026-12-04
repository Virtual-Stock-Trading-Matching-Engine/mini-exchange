package mini_exchange.repository;

import mini_exchange.domain.User;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import javax.sql.DataSource;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

public class JdbcTemplateUserRepository implements UserRepository {
    private final JdbcTemplate jdbcTemplate;

    public JdbcTemplateUserRepository(DataSource dataSource) {
        jdbcTemplate = new JdbcTemplate(dataSource);
    }

    @Override
    public User save(User user) {
        Integer userId = jdbcTemplate.queryForObject("select SEQ_USER.NEXTVAL from dual", Integer.class);
        user.setUserId(userId);
        jdbcTemplate.update(
                "insert into USERS (user_id, login_id, password_hash, name, role, status, created_at) " +
                "values (?, ?, ?, ?, ?, ?, SYSTIMESTAMP)",
                user.getUserId(), user.getLoginId(), user.getPasswordHash(), user.getName(),
                user.getRole(), user.getStatus() == null ? "ACTIVE" : user.getStatus());
        return user;
    }

    @Override
    public Optional<User> findById(Integer userId) {
        List<User> result = jdbcTemplate.query("select * from USERS where user_id = ?",
                userRowMapper(), userId);
        return result.stream().findAny();
    }

    @Override
    public Optional<User> findByLoginId(String loginId) {
        List<User> result = jdbcTemplate.query("select * from USERS where login_id = ?",
                userRowMapper(), loginId);
        return result.stream().findAny();
    }

    @Override
    public List<User> findAll() {
        return jdbcTemplate.query("select * from USERS order by user_id", userRowMapper());
    }

    @Override
    public void updateStatus(Integer userId, String status) {
        jdbcTemplate.update("update USERS set status = ? where user_id = ?", status, userId);
    }

    @Override
    public void updateRole(Integer userId, String role) {
        jdbcTemplate.update("update USERS set role = ? where user_id = ?", role, userId);
    }

    @Override
    public void updateLastLoginAt(Integer userId) {
        jdbcTemplate.update("UPDATE USERS SET last_login_at = SYSTIMESTAMP WHERE user_id = ?", userId);
    }

    private RowMapper<User> userRowMapper() {
        return (rs, rowNum) -> {
            User user = new User();
            user.setUserId(rs.getInt("user_id"));
            user.setLoginId(rs.getString("login_id"));
            user.setPasswordHash(rs.getString("password_hash"));
            user.setName(rs.getString("name"));
            user.setRole(rs.getString("role"));
            user.setStatus(rs.getString("status"));

            Timestamp createdAt = rs.getTimestamp("created_at");
            Timestamp lastLoginAt = rs.getTimestamp("last_login_at");
            user.setCreatedAt(createdAt != null ? createdAt.toLocalDateTime() : null);
            user.setLastLoginAt(lastLoginAt != null ? lastLoginAt.toLocalDateTime() : null);

            return user;
        };
    }
}
