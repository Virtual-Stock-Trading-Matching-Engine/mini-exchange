package mini_exchange.controller;

import jakarta.servlet.http.HttpSession;
import mini_exchange.domain.User;
import mini_exchange.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/users")
public class AdminUserController {

    private final UserService userService;

    public AdminUserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public String listUsers(HttpSession session,
                            Model model,
                            RedirectAttributes redirectAttributes) {
        User loginUser = (User) session.getAttribute("loginUser");
        if (loginUser == null) {
            return "redirect:/login";
        }
        if (!"ADMIN".equals(loginUser.getRole())) {
            redirectAttributes.addFlashAttribute("errorMessage", "관리자만 접근할 수 있는 페이지입니다.");
            return "redirect:/";
        }

        List<User> users = userService.getAllUsers();

        long totalCount = users.size();
        long activeCount = users.stream().filter(u -> "ACTIVE".equals(u.getStatus())).count();
        long lockedCount = users.stream().filter(u -> "LOCKED".equals(u.getStatus())).count();
        long retiredCount = users.stream().filter(u -> "RETIRED".equals(u.getStatus())).count();

        model.addAttribute("users", users);
        model.addAttribute("totalCount", totalCount);
        model.addAttribute("activeCount", activeCount);
        model.addAttribute("lockedCount", lockedCount);
        model.addAttribute("retiredCount", retiredCount);

        return "admin/users";
    }

    @PostMapping("/create")
    public String createUser(@RequestParam String loginId,
                             @RequestParam String name,
                             @RequestParam String password,
                             @RequestParam String role,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        User loginUser = (User) session.getAttribute("loginUser");
        if (loginUser == null || !"ADMIN".equals(loginUser.getRole())) {
            return "redirect:/login";
        }

        try {
            userService.createUser(loginId, name, password, role);
            redirectAttributes.addFlashAttribute("message", "새 계정이 생성되었습니다 (" + loginId + ").");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/{id}/toggle-role")
    public String toggleRole(@PathVariable("id") Integer userId,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        User loginUser = (User) session.getAttribute("loginUser");
        if (loginUser == null || !"ADMIN".equals(loginUser.getRole())) {
            return "redirect:/login";
        }

        try {
            userService.toggleRole(userId, loginUser.getUserId());
            redirectAttributes.addFlashAttribute("message", "계정 권한이 변경되었습니다.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/{id}/toggle-lock")
    public String toggleLock(@PathVariable("id") Integer userId,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        User loginUser = (User) session.getAttribute("loginUser");
        if (loginUser == null || !"ADMIN".equals(loginUser.getRole())) {
            return "redirect:/login";
        }

        try {
            userService.toggleLock(userId, loginUser.getUserId());
            redirectAttributes.addFlashAttribute("message", "계정 상태가 변경되었습니다.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/users";
    }
}