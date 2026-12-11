package com.gruppe4.projekt3_gruppe_4.controller;

import com.gruppe4.projekt3_gruppe_4.enums.CarStatus;
import com.gruppe4.projekt3_gruppe_4.service.StatisticsService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class StatisticsController {
    private final StatisticsService statisticsService;


    public StatisticsController(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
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
        model.addAttribute("totalRevenue", statisticsService.getTotalRevenue());

        return "statistics";
     }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public String handleConversionError(Model model, HttpSession session) {
        model.addAttribute("error", "Check the selected status.");
        return showStatistics(null, "", session, model);
    }
}
