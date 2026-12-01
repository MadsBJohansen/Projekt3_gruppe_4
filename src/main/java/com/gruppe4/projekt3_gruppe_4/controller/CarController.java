package com.gruppe4.projekt3_gruppe_4.controller;

import com.gruppe4.projekt3_gruppe_4.enums.Role;
import com.gruppe4.projekt3_gruppe_4.model.Car;
import com.gruppe4.projekt3_gruppe_4.model.User;
import com.gruppe4.projekt3_gruppe_4.service.LocationService;
import com.gruppe4.projekt3_gruppe_4.service.CarService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;


@Controller
public class CarController {

    private final CarService carService;
    private final LocationService locationService;

    public CarController(CarService carService, LocationService locationService) {
        this.carService = carService;
        this.locationService = locationService;
    }

    @GetMapping("/car/showCars")
    public String showCars(Model model, HttpSession session) {
        if (session.getAttribute("user") == null) {
            return "redirect:/";
        }
        model.addAttribute("car", new Car());
        model.addAttribute("locations", locationService.findAllLocations());
        model.addAttribute("cars", carService.findAllCars());
        return "cars";
    }

    @GetMapping("/car/{carId}/showCar")
    public String showCar(Model model, @PathVariable int carId, HttpSession session) {
        if (session.getAttribute("user") == null) {
            return "redirect:/";
        }
        try {
            Car car = carService.findById(carId);
            model.addAttribute("car", car);
            model.addAttribute("currentCarStatus", carService.getCurrentStatus(carId));
            model.addAttribute("locations", locationService.findAllLocations());
            return "car";
        } catch (IllegalArgumentException e) {
            return "redirect:/car/showCars";
        }
    }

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
        } catch (IllegalArgumentException exception) {
            model.addAttribute("removeCarError", exception.getMessage());
            return showCar(model, carId, session);
        }

        return "redirect:/car/" + carId + "/showCar";
    }

    @PostMapping("/car/editCar")
    public String editCar(@ModelAttribute Car car, Model model, HttpSession session){
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/";
        }
        if (!user.hasRole(Role.DATA_REGISTRATION)) {
            model.addAttribute("error", "Only Data Registration can edit cars");
            return showCar(model, car.getId(), session);
        }
        carService.updateCar(car);
        return "redirect:/car/"+ car.getId() + "/showCar";
    }

    @GetMapping("/car/user-page")
    public String showCreateCarForm(Model model, HttpSession session) {
        if (session.getAttribute("user") == null) {
            return "redirect:/";
        }

        model.addAttribute("car", new Car());
        model.addAttribute("locations", locationService.findAllLocations());
        model.addAttribute("cars", carService.findAllCars());

        return "user-page";
    }

    @PostMapping("/car/cars/create")
    public String createCar(
            @ModelAttribute("car") Car car,
            BindingResult bindingResult,
            @RequestParam(defaultValue = "false") boolean fromCars,
            Model model,
            HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/";
        }
        if (!user.hasRole(Role.DATA_REGISTRATION)) {
            return showCreateCarError(model, fromCars, "Only Data Registration can add new cars");
        }

        if (bindingResult.hasErrors()) {
            return showCreateCarError(model, fromCars,
                    "Enter valid numbers for mileage, price, CO2 emission, and year.");
        }

        try {
            carService.createCar(car);
        } catch (IllegalArgumentException exception) {
            return showCreateCarError(model, fromCars, exception.getMessage());
        }

        return fromCars ? "redirect:/car/showCars" : "redirect:/car/user-page";
    }

    private String showCreateCarError(Model model, boolean fromCars, String message) {
        model.addAttribute("error", message);
        model.addAttribute("openCreateCar", true);
        model.addAttribute("locations", locationService.findAllLocations());
        model.addAttribute("cars", carService.findAllCars());
        return fromCars ? "cars" : "user-page";
    }
}
