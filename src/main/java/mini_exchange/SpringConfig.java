package mini_exchange;

import jakarta.persistence.EntityManager;
import mini_exchange.repository.*;
import mini_exchange.service.MarketService;
import mini_exchange.service.OrderService;
import mini_exchange.service.SurveillanceService;
import mini_exchange.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

@Configuration
public class SpringConfig {

    private final DataSource dataSource;
    private final EntityManager em;

    @Autowired
    public SpringConfig(DataSource dataSource, EntityManager em) {
        this.dataSource = dataSource;
        this.em = em;
    }

    @Bean
    public UserRepository userRepository() {
        return new JdbcTemplateUserRepository(dataSource);
//        return new JdbcUserRepository(dataSource);
//        return new JpaUserRepository(em);
    }

    @Bean
    public UserService userService() {
        return new UserService(userRepository());
    }

    @Bean
    public JdbcTemplateStockRepository stockRepository() {
        return new JdbcTemplateStockRepository(dataSource);
    }

    @Bean
    public JdbcMonitorRepository monitorRepository() {
        return new JdbcMonitorRepository(dataSource);
    }

    @Bean
    public JdbcOrderRepository orderRepository() {
        return new JdbcOrderRepository();
    }

    @Bean
    public OrderService orderService() {
        return new OrderService(dataSource, orderRepository());
    }

    @Bean
    public JpaBrokerRepository brokerRepository() {
        return new JpaBrokerRepository(em);
    }

    @Bean
    public JdbcTemplateSurvAlertRepository survAlertRepository() {
        return new JdbcTemplateSurvAlertRepository(dataSource);
    }

    @Bean
    public MarketService marketService() {
        return new MarketService(stockRepository(), monitorRepository());
    }

    @Bean
    public SurveillanceService surveillanceService() {
        return new SurveillanceService(
                survAlertRepository(),
                stockRepository(),
                monitorRepository(),
                brokerRepository()
        );
    }
}