package mini_exchange.repository;

import jakarta.persistence.EntityManager;
import mini_exchange.domain.User;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

public class JpaUserRepository implements UserRepository {
    private final EntityManager em;

    public JpaUserRepository(EntityManager em) {
        this.em = em;
    }

    @Override
    public User save(User user) {
        Number userId = (Number) em.createNativeQuery("select SEQ_USER.NEXTVAL from dual").getSingleResult();
        user.setUserId(userId.intValue());
        if (user.getStatus() == null) {
            user.setStatus("ACTIVE");
        }
        if (user.getCreatedAt() == null) {
            user.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        }
        em.persist(user);
        return user;
    }

    @Override
    public Optional<User> findById(Integer userId) {
        User user = em.find(User.class, userId);
        return Optional.ofNullable(user);
    }

    @Override
    public Optional<User> findByLoginId(String loginId) {
        List<User> result = em.createNativeQuery(
                        "select * from USERS where login_id = ?", User.class)
                .setParameter(1, loginId).getResultList();
        return result.stream().findAny();
    }

    @Override
    public List<User> findAll() {
        return em.createNativeQuery("select * from USERS order by user_id", User.class)
                .getResultList();
    }

    @Override
    public void updateStatus(Integer userId, String status) {
        User user = em.find(User.class, userId);
        if (user != null) {
            user.setStatus(status);
        }
    }

    @Override
    public void updateRole(Integer userId, String role) {
        User user = em.find(User.class, userId);
        if (user != null) {
            user.setRole(role);
        }
    }
}
