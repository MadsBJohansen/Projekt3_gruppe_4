package com.gruppe4.projekt3_gruppe_4.controller;

import com.gruppe4.projekt3_gruppe_4.enums.CarStatus;
import com.gruppe4.projekt3_gruppe_4.model.Contract;
import com.gruppe4.projekt3_gruppe_4.service.CarService;
import com.gruppe4.projekt3_gruppe_4.service.ContractService;
import com.gruppe4.projekt3_gruppe_4.service.StatisticsService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class StatisticsController {
    private final StatisticsService statisticsService;
    private final ContractService contractService;
    private final CarService carService;

    public StatisticsController(StatisticsService statisticsService, ContractService contractService, CarService carService) {
        this.statisticsService = statisticsService;
        this.contractService = contractService;
        this.carService = carService;
    }

    @GetMapping("/statistics/showStatistics")
    public String showStatistics(@RequestParam(required = false) CarStatus status, @RequestParam(required = false, defaultValue = "") String contractStatus,
                                 HttpSession session, Model model) {
        if (session.getAttribute("user") == null) {
            return "redirect:/";
        }

        //KPI's
        model.addAttribute("rentedCount", statisticsService.getRentedCarCount());
        model.addAttribute("totalPrice", statisticsService.getTotalMonthlyPriceOfRentedCars());

        //Cars by status
        if (status != null) {
            model.addAttribute("cars", statisticsService.getCarsByStatus(status.name()));
        } else {
            model.addAttribute("cars", carService.findAllCarsOrderedByStatus());
        }

        //Contracts by status
        if (contractStatus.equals("Active")){
            model.addAttribute("contracts",contractService.findAllActiveContracts());
        } else if (contractStatus.equals("Completed")) {
            model.addAttribute("contracts",contractService.findAllCompletedContracts());
        } else if (contractStatus.equals("Canceled")){
            model.addAttribute("contracts",contractService.findAllCanceledContracts());
        } else {
            model.addAttribute("contracts",contractService.findContractsOrderedByStatus());
        }
        model.addAttribute("countPerStatus", statisticsService.getCarCountPerStatus());
        model.addAttribute("statuses", CarStatus.values());
        model.addAttribute("selectedStatus", status);
        model.addAttribute("contractStatus", contractStatus);
        model.addAttribute("totalRevenue", statisticsService.getTotalRevenue());

        return "statistics";
     }
}
