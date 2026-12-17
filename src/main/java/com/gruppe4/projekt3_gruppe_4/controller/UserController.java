package com.gruppe4.projekt3_gruppe_4.controller;

import com.gruppe4.projekt3_gruppe_4.enums.CarStatus;
import com.gruppe4.projekt3_gruppe_4.enums.Role;
import com.gruppe4.projekt3_gruppe_4.exceptions.UserException;
import com.gruppe4.projekt3_gruppe_4.service.*;
import com.gruppe4.projekt3_gruppe_4.model.User;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class UserController {

    private final UserService userService;
    private final CarService carService;
    private final StatisticsService statisticsService;
    private final ContractService contractService;
    private final DamageService damageService;

    // Ansvarlige: Rasmus Gøtze, Aleni Agami, Mads Johansen, Gustav Clement
    public UserController(CarService carService, UserService userService, StatisticsService statisticsService, ContractService contractService, DamageService damageService) {
        this.carService = carService;
        this.userService = userService;
        this.statisticsService = statisticsService;
        this.contractService = contractService;
        this.damageService = damageService;
    }



    // Ansvarlige: Gustav Clement, Aleni Agami
    @PostMapping("/user/createUser")
    public String createUser(@ModelAttribute("newUser") User newUser, @RequestParam String password, Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/";
        }
        if (!user.hasRole(Role.ADMIN)) {
            model.addAttribute("error", "Only the administrator of this site have, authorization to create new users");
            return showUserPage(model, session);
        }

        try {
            userService.createUser(newUser, password);
            return "redirect:/user/showUsers";
        } catch (UserException e) {
            model.addAttribute("error", e.getMessage());
            return showUsers(session, model);
        }
    }

    // Ansvarlige: Gustav Clement, Aleni Agami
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
        if (selectedUser == null) {
            model.addAttribute("error", "User not found.");
            return showUsers(session, model);
        }
        model.addAttribute("isSelf", user.getId() == userId);
        model.addAttribute("updateUser", selectedUser);
        model.addAttribute("roles", Role.values());
        return "user";
    }

    // Ansvarlig: Gustav Clement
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

    // Ansvarlige: Gustav Clement, Aleni Agami
    @PostMapping("/user/updateUser")
    public String updateUser(@ModelAttribute("updateUser") User updateUser, Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/";
        }
        if (!user.hasRole(Role.ADMIN)) {
            model.addAttribute("error", "Only the administrator can edit user details");
            return showUserPage(model, session);
        }

        try {
            userService.updateUser(updateUser);
            return "redirect:/user/" + updateUser.getId() + "/showUser";
        } catch (UserException e) {
            model.addAttribute("error", e.getMessage());
            return showUser(updateUser.getId(), model, session);
        }
    }

    // Ansvarlige: Gustav Clement, Aleni Agami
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
            model.addAttribute("error", "User not found.");
            return showUsers(session, model);
        }
        if (targetUser.isActive()) {
            userService.deactivateUser(userId);
        } else {
            userService.activateUser(userId);
        }
        return "redirect:/user/" + userId + "/showUser";
    }

    // Ansvarlig: Gustav Clement
    @GetMapping("/user/showUser-page")
    public String showUserPage(Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (session.getAttribute("user") == null) {
            return "redirect:/";
        }


        model.addAttribute("damageRep", user.hasRole(Role.DAMAGE_AND_REPAIR));
        model.addAttribute("dataReg", user.hasRole(Role.DATA_REGISTRATION));
        model.addAttribute("businessDev", user.hasRole(Role.BUSINESS_DEVELOPER));

        if (user.hasRole(Role.BUSINESS_DEVELOPER)) {
            addBusinessDeveloperData(model);
        }

        if (user.hasRole(Role.DATA_REGISTRATION)) {
            addDataRegistrationData(model);
        }

        if (user.hasRole(Role.DAMAGE_AND_REPAIR)) {
            addDamageRepairData(model);
        }

        return "user-page";
    }

    // Ansvarlige: Gustav Clement, Mads Johansen
    private void addBusinessDeveloperData(Model model) {
        int totalCars = statisticsService.getTotalCarCount();
        int availableCars = statisticsService.getCarCountPerStatus(CarStatus.AVAILABLE);
        int rentedCars = contractService.countAllActiveContracts();
        int otherCars = totalCars - availableCars - rentedCars;

        model.addAttribute("otherCars", otherCars);
        model.addAttribute("totalCars", totalCars);
        model.addAttribute("rentedCars", rentedCars);
        model.addAttribute("availableCars", availableCars);
        model.addAttribute("totalMonthlyPrice", statisticsService.getTotalMonthlyPriceOfRentedCars());
    }

    // Ansvarlige: Gustav Clement, Mads Johansen
    private void addDataRegistrationData(Model model) {
        int totalContracts = contractService.findAllContracts().size();
        int activeContracts = contractService.countAllActiveContracts();
        int upcomingContracts = contractService.findAllUpcomingContracts().size();
        int otherContracts = totalContracts - activeContracts - upcomingContracts;
        model.addAttribute("totalContracts", totalContracts);
        model.addAttribute("activeContracts", activeContracts);
        model.addAttribute("upcomingContracts", upcomingContracts);
        model.addAttribute("otherContracts", otherContracts);

    }

    // Ansvarlig: Gustav Clement
    private void addDamageRepairData(Model model) {
        int pendingContracts = contractService.findPendingContracts().size();
        int totalCars = statisticsService.getTotalCarCount();
        int carsUnderRepair = carService.findCarsByStatus(CarStatus.UNDER_REPAIR.name()).size();
        model.addAttribute("pendingContracts", pendingContracts);
        model.addAttribute("totalCars", totalCars);
        model.addAttribute("underRepair",  carsUnderRepair);
        model.addAttribute("damageCostLastMonth", damageService.getTotalDamageCostLastMonth());
    }


    //Handles wrong input fx, too long, wrong type, @RequestParam missing. Show the same messages for all.
    // Ansvarlig: Aleni Agami
    @ExceptionHandler({
            MethodArgumentNotValidException.class,
            MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class
    })

    public String handleConversionError(Model model, HttpSession session) {
        model.addAttribute("error", "Check the entered values.");
        return showUsers(session, model);
    }

    //Handles wrong data fx, if a row is unique key and already exists or searching for a carId that doesn't exists.
    // Ansvarlige: Aleni Agami, Mads Johansen
    @ExceptionHandler({
            EmptyResultDataAccessException.class,
            DataIntegrityViolationException.class
    })
    public String handleDataError(Model model, HttpSession session) {
        model.addAttribute("error", "The selected user could not be found or saved.");
        return showUsers(session, model);
    }
}
