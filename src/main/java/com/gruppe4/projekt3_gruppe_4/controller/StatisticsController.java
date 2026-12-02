package com.gruppe4.projekt3_gruppe_4.controller;

import com.gruppe4.projekt3_gruppe_4.enums.CarStatus;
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

    public StatisticsController(StatisticsService statisticsService, ContractService contractService) {
        this.statisticsService = statisticsService;
        this.contractService = contractService;
    }

    @GetMapping("/statistics/showStatistics")
    public String showStatistics(@RequestParam(required = false) CarStatus status,
                                 HttpSession session, Model model) {
        if (session.getAttribute("user") == null) {
            return "redirect:/";
        }

        //KPI'er
        model.addAttribute("rentedCount", statisticsService.getRentedCarCount());
        model.addAttribute("totalPrice", statisticsService.getTotalMonthlyPriceOfRentedCars());

        //Biler efter status
        if (status != null) {
            model.addAttribute("cars", statisticsService.getCarsByStatus(status.name()));
        } else {
            model.addAttribute("cars", statisticsService.getAllCars());
        }
        model.addAttribute("countPerStatus", statisticsService.getCarCountPerStatus());
        model.addAttribute("statuses", CarStatus.values());
        model.addAttribute("selectedStatus", status);
        model.addAttribute("activeContracts", statisticsService.getActiveContracts());
        return "statistics";
     }
}
