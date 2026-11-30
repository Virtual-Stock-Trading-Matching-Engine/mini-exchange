package mini_exchange.repository;

import mini_exchange.domain.User;

import java.util.List;
import java.util.Optional;

public interface UserRepository {
    User save(User user);
    Optional<User> findById(Integer userId);
    Optional<User> findByLoginId(String loginId);
    List<User> findAll();
    void updateStatus(Integer userId, String status);
    void updateRole(Integer userId, String role);
}
