package mini_exchange.service;

import mini_exchange.domain.User;
import mini_exchange.repository.UserRepository;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Transactional
    public void createUser(String loginId, String name, String rawPassword, String role) {
        if (isBlank(loginId) || isBlank(name) || isBlank(rawPassword)) {
            throw new IllegalArgumentException("아이디, 이름, 비밀번호를 모두 입력하세요.");
        }
        loginId = loginId.trim();
        name = name.trim();
        if (loginId.getBytes(StandardCharsets.UTF_8).length > 30) {
            throw new IllegalArgumentException("아이디는 영문 30자(한글 10자) 이내로 입력하세요.");
        }
        if (name.getBytes(StandardCharsets.UTF_8).length > 30) {
            throw new IllegalArgumentException("이름은 영문 30자(한글 10자) 이내로 입력하세요.");
        }
        if (!"ADMIN".equals(role) && !"USER".equals(role)) {
            throw new IllegalArgumentException("잘못된 권한 값입니다.");
        }
        if (userRepository.findByLoginId(loginId).isPresent()) {
            throw new IllegalArgumentException("이미 사용 중인 로그인 아이디입니다: " + loginId);
        }

        String hash = passwordEncoder.encode(rawPassword);
        User user = new User();
        user.setLoginId(loginId);
        user.setName(name);
        user.setPasswordHash(hash);
        user.setRole(role);
        user.setStatus("ACTIVE");
        try {
            userRepository.save(user);
        } catch (DuplicateKeyException e) {
            throw new IllegalArgumentException("이미 사용 중인 로그인 아이디입니다: " + loginId);
        }
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    @Transactional
    public void toggleRole(Integer userId, Integer loginUserId) {
        if (userId.equals(loginUserId)) {
            throw new IllegalStateException("본인 계정의 권한은 변경할 수 없습니다.");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 이용자입니다."));
        if ("RETIRED".equals(user.getStatus())) {
            throw new IllegalStateException("퇴직 상태의 계정은 권한을 변경할 수 없습니다.");
        }
        String nextRole = "ADMIN".equals(user.getRole()) ? "USER" : "ADMIN";
        userRepository.updateRole(userId, nextRole);
    }

    @Transactional
    public void toggleLock(Integer userId, Integer loginUserId) {
        if (userId.equals(loginUserId)) {
            throw new IllegalStateException("본인 계정은 잠글 수 없습니다.");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 이용자입니다."));
        if ("RETIRED".equals(user.getStatus())) {
            throw new IllegalStateException("퇴직 상태의 계정은 상태를 변경할 수 없습니다.");
        }
        String nextStatus = "ACTIVE".equals(user.getStatus()) ? "LOCKED" : "ACTIVE";
        userRepository.updateStatus(userId, nextStatus);
    }

    @Transactional
    public User login(String loginId, String rawPassword) {
        User user = userRepository.findByLoginId(loginId)
                .orElseThrow(() -> new IllegalArgumentException("아이디 또는 비밀번호가 올바르지 않습니다."));

        if (!passwordEncoder.matches(rawPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException("아이디 또는 비밀번호가 올바르지 않습니다.");
        }
        if ("LOCKED".equals(user.getStatus())) {
            throw new IllegalStateException("잠금 처리된 계정입니다. 관리자에게 문의하세요.");
        }
        if ("RETIRED".equals(user.getStatus())) {
            throw new IllegalStateException("퇴직 처리된 계정입니다.");
        }

        userRepository.updateLastLoginAt(user.getUserId());
        return user;
    }
}