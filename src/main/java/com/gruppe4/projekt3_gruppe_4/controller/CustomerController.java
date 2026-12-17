package com.gruppe4.projekt3_gruppe_4.controller;

import com.gruppe4.projekt3_gruppe_4.enums.Role;
import com.gruppe4.projekt3_gruppe_4.exceptions.CustomerException;
import com.gruppe4.projekt3_gruppe_4.model.Customer;
import com.gruppe4.projekt3_gruppe_4.model.User;
import com.gruppe4.projekt3_gruppe_4.service.CustomerService;
import com.gruppe4.projekt3_gruppe_4.service.ZipCodeService;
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
public class CustomerController {
    private final CustomerService customerService;
    private final ZipCodeService zipCodeService;

    // Ansvarlig: Mads Johansen
    public CustomerController(CustomerService customerService, ZipCodeService zipCodeService) {
        this.customerService = customerService;
        this.zipCodeService = zipCodeService;
    }

    // Ansvarlig: Mads Johansen
    @GetMapping("/customer/{customerId}/showCustomer")
    public String showCustomer(@PathVariable int customerId,
                               Model model, HttpSession session){
        if(session.getAttribute("user") == null){
            return "redirect:/";
        }

        Customer customer = customerService.findById(customerId);
        model.addAttribute("zipCodes", zipCodeService.findAllZipCodes());
        model.addAttribute("customer", customer);
        model.addAttribute("zipCode", zipCodeService.findById(customer.getZipCodeId()));
        return "customer";
    }

    // Ansvarlige: Mads Johansen, Gustav Clement, Aleni Agami
    @PostMapping("/customer/createCustomer")
    public String createCustomer(@ModelAttribute Customer customer,
                                 Model model, HttpSession session){
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/";
        }
        if (!user.hasRole(Role.DATA_REGISTRATION)) {
            model.addAttribute("error", "Only Data Registration can create new customers");
            return showCustomers("", model ,session);
        }
        try {
            customerService.createCustomer(customer);
            return "redirect:/customer/showCustomers";

        } catch (CustomerException e){
            model.addAttribute("error", e.getMessage());
            return showCustomers(null, model, session);
        }
    }

    // Ansvarlige: Mads Johansen, Gustav Clement, Aleni Agami
    @PostMapping("/customer/updateCustomer")
    public String updateCustomer(@ModelAttribute Customer customer, Model model, HttpSession session){

        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/";
        }
        if (!user.hasRole(Role.DATA_REGISTRATION)) {
            model.addAttribute("error", "Only Data Registration can edit customers");
            return showCustomer(customer.getId(), model, session);
        }

        try {
            customerService.updateCustomer(customer);
            return "redirect:/customer/" + customer.getId() + "/showCustomer";

        } catch (CustomerException e) {
            model.addAttribute("error", e.getMessage());
            return showCustomer(customer.getId(), model, session);
        }
    }

    // Ansvarlige: Mads Johansen, Gustav Clement, Aleni Agami
    @PostMapping("/customer/archiveCustomer")
    public String archiveCustomer(@RequestParam int customerId, Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/";
        }
        if (!user.hasRole(Role.DATA_REGISTRATION)) {
            model.addAttribute("error", "Only Data Registration can archive customers");
            return showCustomers(null, model, session);
        }

        try {
            Customer customer = customerService.findById(customerId);
            customerService.archiveCustomer(customer);
            return "redirect:/customer/showCustomers";
        } catch (CustomerException e) {
            model.addAttribute("error", e.getMessage());
            return showCustomers(null, model, session);
        }
    }

    // Ansvarlig: Mads Johansen
    @GetMapping("/customer/showCustomers")
    public String showCustomers(@RequestParam(required = false) String email, Model model, HttpSession session){
        if (session.getAttribute("user") == null){
            return "redirect:/";
        }

        try {
            if (email == null || email.isBlank()){
                model.addAttribute("customers", customerService.findAllCustomers());
            }else {
                model.addAttribute("customers", customerService.findByEmail(email));
            }
            model.addAttribute("customer", new Customer());
            model.addAttribute("zipCodes", zipCodeService.findAllZipCodes());

            return "customers";

        } catch (CustomerException e) {
            model.addAttribute("error", e.getMessage());
            return "customers";
        }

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
        return showCustomers(null, model, session);
    }

    //Handles wrong data fx, if a row is unique key and already exists or searching for a carId that doesn't exists.
    // Ansvarlige: Aleni Agami, Mads Johansen
    @ExceptionHandler({
            EmptyResultDataAccessException.class,
            DataIntegrityViolationException.class
    })
    public String handleDataError(Model model, HttpSession session) {
        model.addAttribute("error", "The selected customer or zip code could not be found or saved.");
        return showCustomers(null, model, session);
    }
}