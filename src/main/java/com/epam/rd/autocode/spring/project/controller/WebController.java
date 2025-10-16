package com.epam.rd.autocode.spring.project.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.UUID;

@Controller
@RequestMapping("/")
public class WebController {

    @GetMapping
    public String home() {
        return "home"; // шукає templates/home.html
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String register() {
        return "register";
    }
    @GetMapping("books/view/{id}")
    public String viewBookPage(@PathVariable UUID id, Model model) {
        model.addAttribute("bookId", id);
        return "books/book-details";
    }

    @GetMapping("/my-cart")
    public String cartPage() {
        return "my-cart/cart"; // cart.html
    }

    @GetMapping("/my-orders")
    public String showClientOrdersPage() {
        return "my-orders";
    }

    @GetMapping("/employee-board")
    public String showEmployeeBorder() {
        return "employee-board";
    }

    @GetMapping("/work-board")
    public String showWorkBorder() {
        return "work-board";
    }

    @GetMapping("/admin-board")
    public String showAdminBorder() {
        return "admin-board";
    }
}

