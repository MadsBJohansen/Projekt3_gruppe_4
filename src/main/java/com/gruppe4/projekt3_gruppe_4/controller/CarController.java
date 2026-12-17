package com.gruppe4.projekt3_gruppe_4.controller;

import com.gruppe4.projekt3_gruppe_4.enums.CarStatus;
import com.gruppe4.projekt3_gruppe_4.enums.Role;
import com.gruppe4.projekt3_gruppe_4.model.Car;
import com.gruppe4.projekt3_gruppe_4.model.Contract;
import com.gruppe4.projekt3_gruppe_4.model.User;
import com.gruppe4.projekt3_gruppe_4.service.*;
import jakarta.servlet.http.HttpSession;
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
public class CarController {

    private final CarService carService;
    private final LocationService locationService;
    private final ContractService contractService;
    private final CustomerService customerService;
    private final StatisticsService statisticsService;

    // Ansvarlige: Aleni Agami, Gustav Clement, Mads Johansen
    public CarController(CarService carService,
                         LocationService locationService,
                         ContractService contractService,
                         CustomerService customerService,
                         StatisticsService statisticsService) {
        this.carService = carService;
        this.locationService = locationService;
        this.contractService = contractService;
        this.customerService = customerService;
        this.statisticsService = statisticsService;
    }

    // Ansvarlige: Aleni Agami, Mads Johansen
    @GetMapping("/car/showCars")
    public String showCars(Model model, HttpSession session, @RequestParam(required = false) CarStatus status) {
        if (session.getAttribute("user") == null) {
            return "redirect:/";
        }
        if (status != null) {
            model.addAttribute("cars", statisticsService.getCarsByStatus(status.name()));
        } else {
            model.addAttribute("cars", carService.findAllCarsOrderedByStatus());
        }
        if (!model.containsAttribute("car")){
            model.addAttribute("car", new Car());
        }

        model.addAttribute("locations", locationService.findAllLocations());
        model.addAttribute("statuses", CarStatus.values());
        model.addAttribute("selectedStatus", status);
        model.addAttribute("maxCarYear", carService.getMaxCarYear());
        return "cars";
    }

    // Ansvarlige: Mads Johansen, Rasmus Gøtze, Aleni Agami, Gustav Clement
    @GetMapping("/car/{carId}/showCar")
    public String showCar(Model model, @PathVariable int carId, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/";
        }
        try {
            Contract currentContract = contractService.findCurrentContract(carId);
            model.addAttribute("currentContract", currentContract);
            if (currentContract != null) {
                model.addAttribute("currentCustomer", customerService.findById(currentContract.getCustomerId()));
            }
            Car car = carService.findById(carId);
            model.addAttribute("canMarkAsAvailable",
                    user.hasRole(Role.DATA_REGISTRATION) && carService.canMarkAsAvailable(carId));
            model.addAttribute("canRemove", carService.canRemove(carId));
            model.addAttribute("car", car);
            model.addAttribute("currentCarStatus", carService.getCurrentStatus(carId));
            model.addAttribute("statusHistory", carService.findStatusHistory(carId));
            model.addAttribute("locations", locationService.findAllLocations());
            model.addAttribute("allCarContracts", contractService.findAllCarContracts(carId));
            model.addAttribute("maxCarYear", carService.getMaxCarYear());
            return "car";
        } catch (CarException e) {
            model.addAttribute("error", e.getMessage());
            return showCars(model, session, null);
        }
    }

    // Ansvarlige: Aleni Agami, Gustav Clement
    @PostMapping("/car/removeFromRental")
    public String removeCar(@RequestParam int carId, Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/";
        }
        if (!user.hasRole(Role.DATA_REGISTRATION)) {
            model.addAttribute("error", "Only Data Registration can remove cars from rental");
            return showCar(model, carId, session);
        }

        try {
            carService.findById(carId);
            carService.removeCar(carId);
        } catch (CarException exception) {
            model.addAttribute("error", exception.getMessage());
            return showCar(model, carId, session);
        }

        return "redirect:/car/" + carId + "/showCar";
    }

    // Ansvarlige: Mads Johansen, Gustav Clement, Aleni Agami
    @PostMapping("/car/editCar")
    public String editCar(@ModelAttribute Car car, Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/";
        }
        if (!user.hasRole(Role.DATA_REGISTRATION)) {
            model.addAttribute("error", "Only Data Registration can edit cars");
            return showCar(model, car.getId(), session);
        }
        try {
            carService.updateCar(car);
        } catch (CarException exception) {
            model.addAttribute("error", exception.getMessage());
        }
        return showCar(model, car.getId(), session);
    }

    // Ansvarlige: Mads Johansen, Aleni Agami
    @PostMapping("/car/markAsAvailable")
    public String markAsAvailable(@RequestParam int carId, Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/";
        }
        if (!user.hasRole(Role.DATA_REGISTRATION)) {
            model.addAttribute("error", "Only Data Registration can mark cars as available.");
            return showCar(model, carId, session);
        }

        try {
            carService.markAsAvailable(carId);
        } catch (CarException exception) {
            model.addAttribute("error", exception.getMessage());
            return showCar(model, carId, session);
        }

        return "redirect:/car/" + carId + "/showCar";
    }

    // Ansvarlige: Aleni Agami, Mads Johansen, Gustav Clement
    @PostMapping("/car/cars/create")
    public String createCar(
            @ModelAttribute("car") Car car,
            Model model,
            HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/";
        }
        if (!user.hasRole(Role.DATA_REGISTRATION)) {
            model.addAttribute("error", "Only Data Registration can add new cars");
            return showCars(model, session, null);
        }

        try {
            carService.createCar(car);
        } catch (CarException exception) {
            model.addAttribute("error", exception.getMessage());
            model.addAttribute("openCreateCar", true);
            return showCars(model, session, null);
        }

        return "redirect:/car/showCars";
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
        return showCars(model, session, null);
    }

    //Handles wrong data fx, if a row is unique key and already exists or searching for a carId that doesn't exists.
    // Ansvarlige: Aleni Agami, Mads Johansen
    @ExceptionHandler(
            {EmptyResultDataAccessException.class,
                    DataIntegrityViolationException.class
            })

    public String handleDataError(Model model, HttpSession session) {
        model.addAttribute("error", "The selected car or location could not be found or saved.");
        return showCars(model, session, null);
    }
}