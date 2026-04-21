package com.phonestore.controller;

import com.phonestore.dto.CheckoutRequest;
import com.phonestore.entity.Order;
import com.phonestore.entity.User;
import com.phonestore.service.OrderService;
import com.phonestore.service.UserService;
import com.phonestore.service.PhoneService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/orders")
@AllArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
public class OrderController {

    private final OrderService orderService;
    private final UserService userService;
    private final PhoneService phoneService;

    @GetMapping
    public ResponseEntity<List<Order>> getAllOrders() {
        return ResponseEntity.ok(orderService.getAllOrders());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrderById(@PathVariable Long id) {
        Optional<Order> order = orderService.getOrderById(id);
        return order.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/my-orders")
    public ResponseEntity<List<Order>> getMyOrders(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()) {
            Optional<User> user = userService.getUserByUsername(authentication.getName());
            if (user.isPresent()) {
                return ResponseEntity.ok(orderService.getOrdersByUser(user.get()));
            }
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<Order>> getOrdersByStatus(@PathVariable String status) {
        return ResponseEntity.ok(orderService.getOrdersByStatus(status));
    }

    @PostMapping
    public ResponseEntity<Order> createOrder(@RequestBody Order order) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.createOrder(order));
    }

    @PostMapping("/checkout")
    public ResponseEntity<?> checkout(@RequestBody CheckoutRequest checkoutRequest, Authentication authentication) {
        try {
            User checkoutUser;
            if (authentication != null && authentication.isAuthenticated()) {
                Optional<User> user = userService.getUserByUsername(authentication.getName());
                if (!user.isPresent()) {
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Không tìm thấy tài khoản người dùng");
                }
                checkoutUser = user.get();
            } else {
                checkoutUser = userService.getUserByUsername("guest_checkout").orElseGet(() -> {
                    User guestUser = new User();
                    guestUser.setUsername("guest_checkout");
                    guestUser.setEmail("guest_checkout@phonestore.local");
                    guestUser.setPassword("guest_checkout_123");
                    guestUser.setFullName("Khách mua lẻ");
                    return userService.saveUser(guestUser);
                });
            }

            Order order = orderService.createOrderForUser(
                    checkoutUser,
                    checkoutRequest.getCustomerName(),
                    checkoutRequest.getCustomerPhone(),
                    checkoutRequest.getCustomerEmail(),
                    checkoutRequest.getShippingAddress(),
                    checkoutRequest.getPaymentMethod(),
                    checkoutRequest.getNotes(),
                    checkoutRequest.getItems()
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(order);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Lỗi server: " + e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Order> updateOrder(@PathVariable Long id, @RequestBody Order order) {
        Order updatedOrder = orderService.updateOrder(id, order);
        if (updatedOrder != null) {
            return ResponseEntity.ok(updatedOrder);
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(@PathVariable Long id) {
        orderService.deleteOrder(id);
        return ResponseEntity.noContent().build();
    }

    // Cart API endpoint
    @PostMapping("/cart/add/{phoneId}")
    public ResponseEntity<?> addToCart(@PathVariable Long phoneId) {
        try {
            // Validate phone exists
            Optional<com.phonestore.entity.Phone> phone = phoneService.getPhoneById(phoneId);
            if (!phone.isPresent()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Sản phẩm không tồn tại", "status", false));
            }
            
            // Return success response - cart is handled on frontend
            Map<String, Object> response = new HashMap<>();
            response.put("status", true);
            response.put("message", "Thêm vào giỏ hàng thành công");
            response.put("phoneId", phoneId);
            response.put("phoneName", phone.get().getName());
            response.put("price", phone.get().getPrice());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("status", false);
            error.put("error", "Lỗi khi thêm vào giỏ: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
}
