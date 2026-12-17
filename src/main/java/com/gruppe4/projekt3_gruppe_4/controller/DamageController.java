package com.gruppe4.projekt3_gruppe_4.controller;

import com.gruppe4.projekt3_gruppe_4.enums.Role;
import com.gruppe4.projekt3_gruppe_4.model.*;
import com.gruppe4.projekt3_gruppe_4.service.CarService;
import com.gruppe4.projekt3_gruppe_4.service.ContractService;
import com.gruppe4.projekt3_gruppe_4.service.CustomerService;
import com.gruppe4.projekt3_gruppe_4.service.DamageService;
import jakarta.servlet.http.HttpSession;
import com.gruppe4.projekt3_gruppe_4.exceptions.DamageException;
import com.gruppe4.projekt3_gruppe_4.exceptions.CarException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class DamageController {
    private final DamageService damageService;
    private final ContractService contractService;
    private final CarService carService;
    private final CustomerService customerService;

    // Ansvarlig: Gustav Clement
    public DamageController(DamageService damageService, ContractService contractService, CarService carService, CustomerService customerService) {
        this.damageService = damageService;
        this.contractService = contractService;
        this.carService = carService;
        this.customerService = customerService;
    }

    // Ansvarlige: Gustav Clement, Mads Johansen
    @GetMapping("/damage-reports")
    public String showDamageReports(Model model, HttpSession session) {
        if (session.getAttribute("user") == null) {
            return "redirect:/";
        }
        model.addAttribute("contracts", contractService.findContractsWithoutReport());
        model.addAttribute("reports", damageService.findAllReports());
        model.addAttribute("pendingContracts", contractService.findPendingContracts());
        return "damage-reports";
    }

    // Ansvarlige: Gustav Clement, Aleni Agami
    @GetMapping("/damage-reports/{reportId}")
    public String showDamageReport(@PathVariable int reportId, Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/";
        }
        DamageReport report = damageService.findReportByReportId(reportId);
        if (report == null) {
            model.addAttribute("error", "Damage report not found.");
            return showDamageReports(model, session);
        }

        addReportPageData(model, report, user);
        return "damage-report";
    }

    // Ansvarlige: Gustav Clement, Mads Johansen, Aleni Agami
    private void addReportPageData(Model model, DamageReport report, User user) {
        int reportId = report.getId();
        Contract contract = contractService.findById(report.getContractId());

        Damage damage = new Damage();
        damage.setDamageReportId(reportId);

        model.addAttribute("hasDamages", damageService.hasDamages(reportId));
        model.addAttribute("report", report);
        model.addAttribute("contract", contract);
        model.addAttribute("car", carService.findById(contract.getCarId()));
        String currentCarStatus = carService.getCurrentStatus(contract.getCarId());
        model.addAttribute("currentCarStatus", currentCarStatus);
        model.addAttribute("customer", customerService.findById(contract.getCustomerId()));
        model.addAttribute("damages", damageService.findDamagesByReportId(reportId));
        model.addAttribute("totalCost", damageService.calculateTotalCost(reportId));
        model.addAttribute("damage", damage);
        model.addAttribute("pendingContracts", contractService.findPendingContracts());
        model.addAttribute("endDate", contractService.calculateEndDate(contract));
    }

    // Ansvarlige: Gustav Clement, Aleni Agami
    @PostMapping("/damage-reports/create")
    public String createDamageReport(@RequestParam int contractId, HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/";
        }
        if (!user.hasRole(Role.DAMAGE_AND_REPAIR)) {
            model.addAttribute("error", "Only Damage and Repair can create new damage reports");
            return showDamageReports(model, session);
        }
        try {
            int reportId = damageService.createDamageReport(contractId, user.getId());
            return "redirect:/damage-reports/" + reportId;
        } catch (DamageException e) {
            model.addAttribute("error", e.getMessage());
            return showDamageReports(model, session);
        }

    }


    // Ansvarlige: Gustav Clement, Aleni Agami
    @PostMapping("/damage/add")
    public String addDamage(@ModelAttribute("damage")Damage damage, HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/";
        }
        if (!user.hasRole(Role.DAMAGE_AND_REPAIR)) {
            model.addAttribute("error", "Only Damage and Repair can add new damages to reports");
            return showDamageReport(damage.getDamageReportId() ,model, session);
        }
        try {
            damageService.addDamage(damage);
            return "redirect:/damage-reports/" + damage.getDamageReportId();
        } catch (DamageException e) {
            model.addAttribute("error", e.getMessage());
            return showDamageReport(damage.getDamageReportId(), model, session);
        }
    }

    // Ansvarlige: Gustav Clement, Aleni Agami, Mads Johansen
    @PostMapping("/damage-reports/{reportId}/finish")
    public String finishReport(@PathVariable int reportId, HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/";
        }
        if (!user.hasRole(Role.DAMAGE_AND_REPAIR)) {
            model.addAttribute("error", "Only Damage and Repair can finish reports");
            return showDamageReport(reportId ,model, session);
        }

        DamageReport report = damageService.findReportByReportId(reportId);
        if (report == null) {
            model.addAttribute("error", "Damage report not found.");
            return showDamageReports(model, session);
        }

        damageService.finishReport(reportId);
        return "redirect:/damage-reports";
    }

    // Ansvarlig: Gustav Clement
    @PostMapping("/damage-reports/{reportId}/damages/{damageId}/delete")
    public String deleteDamage(@PathVariable int reportId, @PathVariable int damageId, HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/";
        }
        if (!user.hasRole(Role.DAMAGE_AND_REPAIR)) {
            model.addAttribute("error", "Only Damage and Repair can remove damages from reports");
            return showDamageReport(reportId, model, session);
        }
        damageService.deleteDamage(damageId);
        return "redirect:/damage-reports/" + reportId;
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
        return showDamageReports(model, session);
    }

    //Handles wrong data fx, if a row is unique key and already exists or searching for a carId that doesn't exist.
    // Ansvarlige: Aleni Agami, Mads Johansen
    @ExceptionHandler({
            EmptyResultDataAccessException.class,
            DataIntegrityViolationException.class
    })
    public String handleDataError(Model model, HttpSession session) {
        model.addAttribute("error", "The selected damage report or contract could not be found or saved.");
        return showDamageReports(model, session);
    }

    // Ansvarlig: Aleni Agami
    @ExceptionHandler(CarException.class)
    public String handleCarError(CarException e, Model model, HttpSession session) {
        model.addAttribute("error", e.getMessage());
        return showDamageReports(model, session);
    }
}
