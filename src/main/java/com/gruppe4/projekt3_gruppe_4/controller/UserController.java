package com.gruppe4.projekt3_gruppe_4.controller;

import com.gruppe4.projekt3_gruppe_4.enums.Role;
import com.gruppe4.projekt3_gruppe_4.exceptions.UserException;
import com.gruppe4.projekt3_gruppe_4.model.Car;
import com.gruppe4.projekt3_gruppe_4.model.Customer;
import com.gruppe4.projekt3_gruppe_4.service.*;
import com.gruppe4.projekt3_gruppe_4.model.User;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class UserController {
    private final CustomerService customerService;
    private final ZipCodeService zipCodeService;
    private final UserService userService;
    private final CarService carService;

    public UserController(CarService carService,
                          CustomerService customerService,
                          LocationService locationService,
                          ZipCodeService zipCodeService, UserService userService) {
        this.carService = carService;
        this.customerService = customerService;
        this.zipCodeService = zipCodeService;
        this.userService = userService;
    }

    @GetMapping("/user/showUser-page")
    public String showUserPage(Model model, HttpSession session) {
        if (session.getAttribute("user") == null) {
            return "redirect:/";
        }

        model.addAttribute("customer", new Customer());
        model.addAttribute("zipCodes", zipCodeService.findAllZipCodes());

        return "user-page";
    }

    @PostMapping("/user/createUser")
    public String createUser(@ModelAttribute("newUser") User newUser, @RequestParam String password, Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/";
        }
        if (!user.hasRole(Role.ADMIN)) {
            model.addAttribute("error", "Only the administrator of this site have, authorization to create new users");
            return "user-page";
        }

        try {
            userService.createUser(newUser, password);
            return "redirect:/user/showUsers";
        } catch (UserException e) {
            model.addAttribute("error", e.getMessage());
            return showUsers(session, model);
        }
    }

    @GetMapping("/user/{userId}/showUser")
    public String showUser(@PathVariable int userId, Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/";
        }
        if (!user.hasRole(Role.ADMIN)) {
            model.addAttribute("error", "Only the administrator of this site have, access to this page");
            return showUserPage(model, session);
        }

        User selectedUser = userService.findUserById(userId);
        model.addAttribute("isSelf", user.getId() == userId);
        model.addAttribute("updateUser", selectedUser);
        model.addAttribute("roles", Role.values());
        return "user";
    }

    @GetMapping("/user/showUsers")
    public String showUsers(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/";
        }
        if (!user.hasRole(Role.ADMIN)) {
            model.addAttribute("error", "Only the administrator of this site can access, the userlist");
            return showUserPage(model, session);
        }

        model.addAttribute("userlist", userService.findAllUsers());
        model.addAttribute("newUser", new User());
        model.addAttribute("roles", Role.values());
        return "users";
    }

    @PostMapping("/user/updateUser")
    public String updateUser(@ModelAttribute("updateUser") User updateUser, Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/";
        }
        if (!user.hasRole(Role.ADMIN)) {
            model.addAttribute("Only the administrator of the site have authorization to edit a user details");
            return showUserPage(model, session);
        }

        try {
            userService.updateUser(updateUser);
            return "redirect:/user/" + updateUser.getId() + "/showUser";
        } catch (UserException e) {
            return showUser(updateUser.getId(), model, session);
        }
    }

    @PostMapping("/user/updateActiveStatus")
    public String updateActiveStatus(@RequestParam int userId,
                                     Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/";
        }
        if (!user.hasRole(Role.ADMIN)) {
            model.addAttribute("error", "Only the admin have authorization to change a users active status");
            return showUserPage(model, session);
        }
        if (user.getId() == userId) {
            model.addAttribute("error", "You can't deactivate yourself");
            return showUser(userId, model, session);
        }
        User targetUser = userService.findUserById(userId);
        if (targetUser == null) {
            return "redirect:/user/showUsers";
        }
        if (targetUser.isActive()) {
            userService.deactivateUser(userId);
        } else {
            userService.activateUser(userId);
        }
        return "redirect:/user/" + userId + "/showUser";
    }
}
