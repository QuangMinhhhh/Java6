package com.phonestore.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.phonestore.entity.Phone;
import com.phonestore.repository.OrderRepository;
import com.phonestore.repository.PhoneRepository;
import com.phonestore.repository.UserRepository;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    @Autowired
    private PhoneRepository phoneRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OrderRepository orderRepository;

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("totalProducts", phoneRepository.count());
        model.addAttribute("totalUsers", userRepository.count());
        model.addAttribute("totalOrders", orderRepository.count());
        return "admin/admin";
    }

    @GetMapping("/products")
    public String manageProducts(Model model) {
        model.addAttribute("products", phoneRepository.findAll());
        return "admin/admin-products";
    }

    @PostMapping("/products/delete/{id}")
    public String deleteProduct(@PathVariable Long id) {
        phoneRepository.deleteById(id);
        return "redirect:/admin/products";
    }

    @GetMapping("/products/edit/{id}")
    public String editProduct(@PathVariable Long id, Model model) {
        Phone phone = phoneRepository.findById(id).orElse(null);
        if (phone != null) {
            model.addAttribute("phone", phone);
            return "admin/admin-product-form";
        }
        return "redirect:/admin/products";
    }

    @PostMapping("/products/save")
    public String saveProduct(@ModelAttribute Phone phone) {
        phoneRepository.save(phone);
        return "redirect:/admin/products";
    }

    @GetMapping("/users")
    public String manageUsers(Model model) {
        model.addAttribute("users", userRepository.findAll());
        return "admin/admin-users";
    }

    @PostMapping("/users/delete/{id}")
    public String deleteUser(@PathVariable Long id) {
        userRepository.deleteById(id);
        return "redirect:/admin/users";
    }

    @GetMapping("/orders")
    public String manageOrders(Model model) {
        model.addAttribute("orders", orderRepository.findAll());
        return "admin/admin-orders";
    }

    @PostMapping("/orders/delete/{id}")
    public String deleteOrder(@PathVariable Long id) {
        orderRepository.deleteById(id);
        return "redirect:/admin/orders";
    }
}
