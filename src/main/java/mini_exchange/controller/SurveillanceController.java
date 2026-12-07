package mini_exchange.controller;

import jakarta.servlet.http.HttpSession;
import mini_exchange.domain.Stock;
import mini_exchange.domain.SurvAlert;
import mini_exchange.domain.User;
import mini_exchange.service.SurveillanceService;
import mini_exchange.service.SurveillanceService.StatItem;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Controller
public class SurveillanceController {

    private final SurveillanceService surveillanceService;

    public SurveillanceController(SurveillanceService surveillanceService) {
        this.surveillanceService = surveillanceService;
    }

    @GetMapping("/surveillance")
    public String surveillanceDashboard(
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to,
            @RequestParam(required = false) String stockCode,
            @RequestParam(required = false) String alertType,
            @RequestParam(required = false) String brokerCode,
            @RequestParam(required = false) String accountNo,
            HttpSession session,
            Model model) {

        User loginUser = (User) session.getAttribute("loginUser");
        if (loginUser == null) {
            return "redirect:/login";
        }
        if (!"ADMIN".equals(loginUser.getRole())) {
            return "redirect:/stocks";
        }

        if (from == null && to == null) {
            from = LocalDate.now().atStartOfDay().format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"));
        }

        List<Stock> allStocks = surveillanceService.findAllStocks();
        Map<String, String> stockNameMap = surveillanceService.getStockNameMap(allStocks);
        Map<String, String> brokerNameMap = surveillanceService.getBrokerNameMap();

        SurvAlert.Search search = surveillanceService.makeSearch(from, to, stockCode, alertType, brokerCode, accountNo);
        List<SurvAlert> alerts = surveillanceService.searchAlerts(search);

        Map<String, Long> typeCounts = surveillanceService.countByAlertType(search);
        List<StatItem> stockCounts = surveillanceService.countByStock(search, stockNameMap);
        List<StatItem> brokerCounts = surveillanceService.countByBroker(search, brokerNameMap);
        List<Stock> warningStocks = surveillanceService.findWarningStocks(allStocks);
        long haltedCount = warningStocks.stream()
                .filter(s -> "HALTED".equalsIgnoreCase(s.getTradeStatus()))
                .count();

        long maxStockCount = stockCounts.isEmpty() ? 1 : stockCounts.get(0).getCount();
        long maxBrokerCount = brokerCounts.isEmpty() ? 1 : brokerCounts.get(0).getCount();

        model.addAttribute("now", LocalDateTime.now());
        model.addAttribute("stocks", allStocks);
        model.addAttribute("stockNameMap", stockNameMap);
        model.addAttribute("brokerNameMap", brokerNameMap);
        model.addAttribute("alerts", alerts);
        model.addAttribute("typeCounts", typeCounts);
        model.addAttribute("stockCounts", stockCounts);
        model.addAttribute("brokerCounts", brokerCounts);
        model.addAttribute("maxStockCount", maxStockCount);
        model.addAttribute("maxBrokerCount", maxBrokerCount);
        model.addAttribute("warningStocks", warningStocks);
        model.addAttribute("haltedCount", haltedCount);
        model.addAttribute("evidenceMap", surveillanceService.buildEvidenceMap(alerts));

        model.addAttribute("paramFrom", from);
        model.addAttribute("paramTo", to);
        model.addAttribute("paramStockCode", stockCode);
        model.addAttribute("paramAlertType", alertType);
        model.addAttribute("paramBrokerCode", brokerCode);
        model.addAttribute("paramAccountNo", accountNo);

        return "surveillance/dashboard";
    }
}