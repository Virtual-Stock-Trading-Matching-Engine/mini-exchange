package mini_exchange.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Collections;

@Controller
public class StockController {

    @GetMapping({"/", "/stocks"})
    public String stockList(HttpSession session, Model model) {
        if (session.getAttribute("loginUser") == null) {
            return "redirect:/login";
        }
        model.addAttribute("stocks", Collections.emptyList());
            return "list"; // src/main/resources/templates/stocks.html 파일이 있어야 합니다
    }
}