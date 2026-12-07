package mini_exchange.repository;

import jakarta.persistence.EntityManager;
import mini_exchange.domain.Broker;

import java.util.List;

public class JpaBrokerRepository {
    private final EntityManager em;

    public JpaBrokerRepository(EntityManager em) {
        this.em = em;
    }

    public List<Broker> findAll() {
        return em.createNativeQuery("select * from BROKER order by broker_code", Broker.class)
                .getResultList();
    }
}
