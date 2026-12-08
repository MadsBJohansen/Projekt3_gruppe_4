package com.gruppe4.projekt3_gruppe_4.controller;

import com.gruppe4.projekt3_gruppe_4.enums.CarStatus;
import com.gruppe4.projekt3_gruppe_4.enums.Role;
import com.gruppe4.projekt3_gruppe_4.model.Contract;
import com.gruppe4.projekt3_gruppe_4.model.Damage;
import com.gruppe4.projekt3_gruppe_4.model.DamageReport;
import com.gruppe4.projekt3_gruppe_4.model.User;
import com.gruppe4.projekt3_gruppe_4.service.CarService;
import com.gruppe4.projekt3_gruppe_4.service.ContractService;
import com.gruppe4.projekt3_gruppe_4.service.CustomerService;
import com.gruppe4.projekt3_gruppe_4.service.DamageService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class DamageController {
    private final DamageService damageService;
    private final ContractService contractService;
    private final CarService carService;
    private final CustomerService customerService;

    public DamageController(DamageService damageService, ContractService contractService, CarService carService, CustomerService customerService) {
        this.damageService = damageService;
        this.contractService = contractService;
        this.carService = carService;
        this.customerService = customerService;
    }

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

    @GetMapping("/damage-reports/{reportId}")
    public String showDamageReport(@PathVariable int reportId, Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/";
        }
        DamageReport report = damageService.findReportByReportId(reportId);
        if (report == null) {
            return "redirect:/damage-reports";
        }

        addReportPageData(model, report, user);
        return "damage-report";
    }

    private void addReportPageData(Model model, DamageReport report, User user) {
        int reportId = report.getId();
        Contract contract = contractService.findById(report.getContractId());

        Damage damage = new Damage();
        damage.setDamageReportId(reportId);

        model.addAttribute("report", report);
        model.addAttribute("contract", contract);
        model.addAttribute("car", carService.findById(contract.getCarId()));
        String currentCarStatus = carService.getCurrentStatus(contract.getCarId());
        model.addAttribute("currentCarStatus", currentCarStatus);
        model.addAttribute("canSendToRepair", sendToRepairError(user, contract, currentCarStatus) == null);
        model.addAttribute("customer", customerService.findById(contract.getCustomerId()));
        model.addAttribute("damages", damageService.findDamagesByReportId(reportId));
        model.addAttribute("totalCost", damageService.calculateTotalCost(reportId));
        model.addAttribute("damage", damage);
        model.addAttribute("pendingContracts", contractService.findPendingContracts());
        model.addAttribute("endDate", contractService.calculateEndDate(contract));
    }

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
        } catch (IllegalStateException e) {
            return "redirect:/damage-reports";
        }

    }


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
        } catch (IllegalArgumentException e ) {
            model.addAttribute("error", e.getMessage());
            return "redirect:/damage-reports/" + damage.getDamageReportId();
        }
    }

    @PostMapping("/damage-reports/{reportId}/send-to-repair")
    public String sendToRepair(@PathVariable int reportId, HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/";
        }

        DamageReport report = damageService.findReportByReportId(reportId);
        if (report == null) {
            return "redirect:/damage-reports";
        }

        Contract contract = contractService.findById(report.getContractId());
        int carId = contract.getCarId();

        String error = sendToRepairError(user, contract, carService.getCurrentStatus(carId));
        if (error != null) {
            model.addAttribute("error", error);
            return showDamageReport(reportId, model, session);
        }

        carService.changeStatus(carId, CarStatus.UNDER_REPAIR);
        return "redirect:/damage-reports/" + reportId;
    }

    private String sendToRepairError(User user, Contract contract, String currentCarStatus) {
        if (!user.hasRole(Role.DAMAGE_AND_REPAIR)) {
            return "Only Damage and Repair can send cars to repair.";
        }
        if (!CarStatus.RETURNED.name().equals(currentCarStatus)) {
            return "Only returned cars can be sent to repair.";
        }
//        if (!contractService.isLatestContract(contract)) {
//            return "Only the latest contract's damage report can send this car to repair.";
//        }
        return null;
    }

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
        damageService.finishReport(reportId);
        return "redirect:/damage-reports";
    }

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
}
