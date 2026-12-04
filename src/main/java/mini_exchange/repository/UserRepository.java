package mini_exchange.repository;

import mini_exchange.domain.User;

import java.util.List;
import java.util.Optional;

public interface UserRepository {
    public List<User> findAll();
    public Optional<User> findById(Integer userId);
    public Optional<User> findByLoginId(String loginId);
    public User save(User user);
    public void updateRole(Integer userId, String newRole);
    public void updateStatus(Integer userId, String newStatus);
    public void updateLastLoginAt(Integer userId);
}