package mini_exchange.controller;

import jakarta.servlet.http.HttpSession;
import mini_exchange.domain.Order;
import mini_exchange.domain.User;
import mini_exchange.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/orders")
    public ResponseEntity<Object> submit(Order order, HttpSession session) {
        ResponseEntity<Object> denied = checkAdmin(session);
        if (denied != null) {
            return denied;
        }
        try {
            return ResponseEntity.ok(orderService.submitOrder(order));
        } catch (IllegalArgumentException e) {
            return error(HttpStatus.BAD_REQUEST, e.getMessage());
        } catch (IllegalStateException e) {
            return error(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    @PostMapping("/orders/cancel")
    public ResponseEntity<Object> cancel(@RequestParam String stockCode,
                                         @RequestParam String brokerCode,
                                         @RequestParam Integer orderSeq,
                                         HttpSession session) {
        ResponseEntity<Object> denied = checkAdmin(session);
        if (denied != null) {
            return denied;
        }
        try {
            return ResponseEntity.ok(orderService.cancelOrder(stockCode, brokerCode, orderSeq));
        } catch (IllegalArgumentException e) {
            return error(HttpStatus.BAD_REQUEST, e.getMessage());
        } catch (IllegalStateException e) {
            return error(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    @PostMapping("/market/open")
    public ResponseEntity<Object> openMarket(HttpSession session) {
        ResponseEntity<Object> denied = checkAdmin(session);
        if (denied != null) {
            return denied;
        }
        try {
            orderService.openMarket();
            return ResponseEntity.ok(Map.of("message", "장 시작 처리가 끝났습니다."));
        } catch (IllegalArgumentException e) {
            return error(HttpStatus.BAD_REQUEST, e.getMessage());
        } catch (IllegalStateException e) {
            return error(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    private ResponseEntity<Object> checkAdmin(HttpSession session) {
        User loginUser = (User) session.getAttribute("loginUser");
        if (loginUser == null) {
            return error(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다.");
        }
        if (!"ADMIN".equals(loginUser.getRole())) {
            return error(HttpStatus.FORBIDDEN, "관리자만 주문을 처리할 수 있습니다.");
        }
        return null;
    }

    private ResponseEntity<Object> error(HttpStatus status, String message) {
        String firstLine = message == null ? "" : message.split("\n")[0];
        return ResponseEntity.status(status).body(Map.of("message", firstLine));
    }
}
