package mini_exchange.controller;

import jakarta.servlet.http.HttpSession;
import mini_exchange.domain.MarketSnapshot;
import mini_exchange.domain.Order;
import mini_exchange.service.MarketService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class MarketController {

    private final MarketService marketService;

    public MarketController(MarketService marketService) {
        this.marketService = marketService;
    }

    @GetMapping({"/", "/stocks"})
    public String stockList(HttpSession session, Model model) {
        if (session.getAttribute("loginUser") == null) {
            return "redirect:/login";
        }
        model.addAttribute("stocks", marketService.findAllStocks());
        return "stocks/list";
    }

    @GetMapping("/stocks/{stockCode}")
    public String stockMonitor(@PathVariable("stockCode") String stockCode, HttpSession session, Model model,
                               RedirectAttributes redirectAttributes) {
        if (session.getAttribute("loginUser") == null) {
            return "redirect:/login";
        }
        try {
            addSnapshot(stockCode, model);
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/stocks";
        }
        return "stocks/monitor";
    }

    @GetMapping("/stocks/{stockCode}/live")
    public String stockMonitorLive(@PathVariable("stockCode") String stockCode, HttpSession session, Model model,
                                   RedirectAttributes redirectAttributes) {
        if (session.getAttribute("loginUser") == null) {
            return "redirect:/login";
        }
        try {
            addSnapshot(stockCode, model);
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/stocks";
        }
        return "stocks/monitor :: live";
    }

    private void addSnapshot(String stockCode, Model model) {
        MarketSnapshot snapshot = marketService.getMarketSnapshot(stockCode, 15);
        List<Order.Book> orderBook = snapshot.getOrderBook();

        int maxBookQty = orderBook.stream()
                .mapToInt(Order.Book::getQty)
                .max()
                .orElse(1);

        model.addAttribute("stock", snapshot.getStock());
        model.addAttribute("askOrders", marketService.getAskOrders(orderBook));
        model.addAttribute("bidOrders", marketService.getBidOrders(orderBook));
        model.addAttribute("recentTrades", snapshot.getRecentTrades());
        model.addAttribute("maxBookQty", maxBookQty);
    }
}