package com.gruppe4.projekt3_gruppe_4.controller;

import com.gruppe4.projekt3_gruppe_4.model.User;
import com.gruppe4.projekt3_gruppe_4.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class LoginController {
    private final UserService userService;

    // Ansvarlig: Gustav Clement
    public LoginController(UserService userService) {
        this.userService = userService;
    }

    // Ansvarlige: Gustav Clement, Mads Johansen
    @PostMapping("/login")
    public String login(@RequestParam String username,
                        @RequestParam String password,
                        HttpSession session,
                        Model model) {
        User user = userService.login(username, password);

        if (user != null) {
            session.setAttribute("user", user);
            return "redirect:/user/showUser-page";
        }
        model.addAttribute("error", "invalid username or password");
        return "index";
    }

    // Ansvarlig: Gustav Clement
    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

    //Handles if @RequestParam missing.
    // Ansvarlig: Aleni Agami
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public String handleMissingLoginValues(Model model) {
        model.addAttribute("error", "Username and password are required.");
        return "index";
    }
}
