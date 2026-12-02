package com.gruppe4.projekt3_gruppe_4.controller;

import com.gruppe4.projekt3_gruppe_4.model.Customer;
import com.gruppe4.projekt3_gruppe_4.model.ZipCode;
import com.gruppe4.projekt3_gruppe_4.service.*;
import com.gruppe4.projekt3_gruppe_4.model.User;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class UserController {
    private final CustomerService customerService;
    private final ZipCodeService zipCodeService;

    public UserController(CustomerService customerService,
                          ZipCodeService zipCodeService) {
        this.customerService = customerService;
        this.zipCodeService = zipCodeService;
    }

    @GetMapping("/user/showUser-page")
    public String showUserPage(Model model, HttpSession session) {
        if (session.getAttribute("user") == null){
            return "redirect:/";
        }

        model.addAttribute("customer", new Customer());
        model.addAttribute("zipCodes", zipCodeService.findAllZipCodes());

        return "user-page";
    }
}
