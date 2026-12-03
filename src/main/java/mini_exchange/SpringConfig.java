package mini_exchange;

import mini_exchange.repository.UserRepository;
import mini_exchange.service.UserService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
public class SpringConfig {

    private final JdbcTemplate jdbcTemplate;

    public SpringConfig(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Bean
    public UserRepository userRepository() {
        return new UserRepository(jdbcTemplate);
    }

    @Bean
    public UserService userService() {
        return new UserService(userRepository());
    }
}