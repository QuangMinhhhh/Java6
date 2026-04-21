package com.phonestore.controller;

import com.phonestore.service.PhoneService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
@AllArgsConstructor
public class WebController {

    private final PhoneService phoneService;

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("phones", phoneService.getAvailablePhones());
        return "index";
    }

    @GetMapping("/home")
    public String home(Model model) {
        model.addAttribute("phones", phoneService.getAvailablePhones());
        return "index";
    }

    @GetMapping("/products")
    public String products(Model model) {
        model.addAttribute("phones", phoneService.getAvailablePhones());
        return "products";
    }

    @GetMapping("/product/{id}")
    public String productDetail(@PathVariable Long id, Model model) {
        model.addAttribute("phones", phoneService.getAvailablePhones());
        return "product-detail";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String register() {
        return "register";
    }

    @GetMapping("/cart")
    public String cart(Model model) {
        model.addAttribute("phones", phoneService.getAvailablePhones());
        return "cart";
    }

    @GetMapping("/checkout")
    public String checkout(Model model) {
        model.addAttribute("phones", phoneService.getAvailablePhones());
        return "cart";
    }

    @GetMapping("/orders")
    public String orders() {
        return "orders";
    }

    @GetMapping("/account")
    public String account() {
        return "account";
    }
}
