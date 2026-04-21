package com.phonestore.service;

import com.phonestore.dto.CheckoutItemRequest;
import com.phonestore.entity.Order;
import com.phonestore.entity.OrderItem;
import com.phonestore.entity.Phone;
import com.phonestore.entity.User;
import com.phonestore.repository.OrderRepository;
import com.phonestore.repository.OrderItemRepository;
import com.phonestore.repository.PhoneRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@AllArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final PhoneRepository phoneRepository;

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public Optional<Order> getOrderById(Long id) {
        return orderRepository.findById(id);
    }

    public List<Order> getOrdersByUser(User user) {
        return orderRepository.findByUserIdOrderByOrderDateDesc(user.getId());
    }

    public List<Order> getOrdersByStatus(String status) {
        return orderRepository.findByStatus(status);
    }

    @Transactional
    public Order createOrder(Order order) {
        order.setOrderDate(LocalDateTime.now());
        order.setStatus("PENDING");
        if (order.getTotalPrice() == null) {
            order.setTotalPrice(BigDecimal.ZERO);
        }
        return orderRepository.save(order);
    }

    @Transactional
    public Order createOrderForUser(User user,
                                    String customerName,
                                    String customerPhone,
                                    String customerEmail,
                                    String shippingAddress,
                                    String paymentMethod,
                                    String notes,
                                    List<CheckoutItemRequest> items) {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Gio hang trong");
        }

        if (shippingAddress == null || shippingAddress.trim().isEmpty()) {
            throw new IllegalArgumentException("Vui long nhap dia chi giao hang");
        }

        if (customerName == null || customerName.trim().isEmpty()) {
            throw new IllegalArgumentException("Vui long nhap ten nguoi nhan");
        }

        if (customerPhone == null || customerPhone.trim().isEmpty()) {
            throw new IllegalArgumentException("Vui long nhap so dien thoai nguoi nhan");
        }

        if (customerEmail == null || customerEmail.trim().isEmpty()) {
            throw new IllegalArgumentException("Vui long nhap email nguoi nhan");
        }

        if (paymentMethod == null || paymentMethod.trim().isEmpty()) {
            throw new IllegalArgumentException("Vui long chon phuong thuc thanh toan");
        }

        Order order = new Order();
        order.setUser(user);
        order.setOrderDate(LocalDateTime.now());
        order.setStatus("PENDING");
        order.setCustomerName(customerName.trim());
        order.setCustomerPhone(customerPhone.trim());
        order.setCustomerEmail(customerEmail.trim());
        order.setShippingAddress(shippingAddress);
        order.setPaymentMethod(paymentMethod.trim().toUpperCase());
        order.setNotes(notes);
        order.setTotalPrice(BigDecimal.ZERO);
        order = orderRepository.save(order);

        BigDecimal totalPrice = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();

        for (CheckoutItemRequest itemRequest : items) {
            if (itemRequest.getPhoneId() == null) {
                throw new IllegalArgumentException("Lỗi: ID sản phẩm bị thiếu. Vui lòng thêm sản phẩm lại vào giỏ hàng");
            }
            
            if (itemRequest.getQuantity() == null) {
                throw new IllegalArgumentException("Lỗi: Số lượng sản phẩm bị thiếu. Vui lòng thêm sản phẩm lại vào giỏ hàng");
            }
            
            if (itemRequest.getQuantity() <= 0) {
                throw new IllegalArgumentException("Lỗi: Số lượng sản phẩm phải lớn hơn 0");
            }

            Phone phone = phoneRepository.findById(itemRequest.getPhoneId())
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sản phẩm ID: " + itemRequest.getPhoneId()));

            if (!Boolean.TRUE.equals(phone.getActive())) {
                throw new IllegalArgumentException("Sản phẩm tạm thời không khả dụng: " + phone.getName());
            }

            if (phone.getQuantity() < itemRequest.getQuantity()) {
                throw new IllegalArgumentException("Số lượng tồn kho không đủ cho sản phẩm: " + phone.getName() + 
                    " (Còn lại: " + phone.getQuantity() + ", Yêu cầu: " + itemRequest.getQuantity() + ")");
            }

            BigDecimal discount = phone.getDiscountPercent() == null ? BigDecimal.ZERO : phone.getDiscountPercent();
            BigDecimal unitPrice = phone.getPrice()
                    .multiply(BigDecimal.ONE.subtract(discount.divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP)))
                    .setScale(2, RoundingMode.HALF_UP);
            BigDecimal itemTotal = unitPrice.multiply(BigDecimal.valueOf(itemRequest.getQuantity()));

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setPhone(phone);
            orderItem.setQuantity(itemRequest.getQuantity());
            orderItem.setPrice(unitPrice);
            orderItem.setDiscountPercent(discount);
            orderItem.setTotalPrice(itemTotal);
            orderItem = orderItemRepository.save(orderItem);
            orderItems.add(orderItem);

            phone.setQuantity(phone.getQuantity() - itemRequest.getQuantity());
            phoneRepository.save(phone);

            totalPrice = totalPrice.add(itemTotal);
        }

        order.setOrderItems(orderItems);
        order.setTotalPrice(totalPrice.setScale(2, RoundingMode.HALF_UP));
        return orderRepository.save(order);
    }

    @Transactional
    public Order updateOrder(Long id, Order order) {
        Optional<Order> existingOrder = orderRepository.findById(id);
        if (existingOrder.isPresent()) {
            Order orderToUpdate = existingOrder.get();
            if (order.getStatus() != null) {
                orderToUpdate.setStatus(order.getStatus());
            }
            if (order.getShippingAddress() != null) {
                orderToUpdate.setShippingAddress(order.getShippingAddress());
            }
            if (order.getPaymentMethod() != null) {
                orderToUpdate.setPaymentMethod(order.getPaymentMethod());
            }
            if (order.getNotes() != null) {
                orderToUpdate.setNotes(order.getNotes());
            }
            if (order.getDeliveryDate() != null) {
                orderToUpdate.setDeliveryDate(order.getDeliveryDate());
            }
            return orderRepository.save(orderToUpdate);
        }
        return null;
    }

    @Transactional
    public void addOrderItem(Long orderId, OrderItem orderItem) {
        Optional<Order> order = orderRepository.findById(orderId);
        if (order.isPresent()) {
            orderItem.setOrder(order.get());
            orderItemRepository.save(orderItem);
            updateOrderTotalPrice(orderId);
        }
    }

    @Transactional
    public void removeOrderItem(Long orderItemId) {
        Optional<OrderItem> orderItem = orderItemRepository.findById(orderItemId);
        if (orderItem.isPresent()) {
            Long orderId = orderItem.get().getOrder().getId();
            orderItemRepository.deleteById(orderItemId);
            updateOrderTotalPrice(orderId);
        }
    }

    private void updateOrderTotalPrice(Long orderId) {
        Optional<Order> order = orderRepository.findById(orderId);
        if (order.isPresent()) {
            List<OrderItem> items = orderItemRepository.findByOrderId(orderId);
            BigDecimal total = BigDecimal.ZERO;
            for (OrderItem item : items) {
                total = total.add(item.getTotalPrice());
            }
            order.get().setTotalPrice(total);
            orderRepository.save(order.get());
        }
    }

    public void deleteOrder(Long id) {
        orderRepository.deleteById(id);
    }
}
