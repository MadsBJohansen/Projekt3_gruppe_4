package com.gruppe4.projekt3_gruppe_4.controller;


import com.gruppe4.projekt3_gruppe_4.enums.Role;
import com.gruppe4.projekt3_gruppe_4.exceptions.LocationException;
import com.gruppe4.projekt3_gruppe_4.model.Location;
import com.gruppe4.projekt3_gruppe_4.service.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import com.gruppe4.projekt3_gruppe_4.model.User;
import org.springframework.web.bind.annotation.*;

@Controller
public class LocationController {

        private final LocationService locationService;
        private final ZipCodeService zipCodeService;   // til postnummer-dropdown

        public LocationController(LocationService locationService, ZipCodeService zipCodeService) {
            this.locationService = locationService;
            this.zipCodeService = zipCodeService;
        }

        @GetMapping("/location/showLocations")
        public String showLocations(Model model, HttpSession session) {
            User user = (User) session.getAttribute("user");
            if (user == null) {
                return "redirect:/";
            }
            if (!user.hasRole(Role.ADMIN)) {
                return "redirect:/user/showUser-page";
            }
            model.addAttribute("locations", locationService.findAllLocations());
            model.addAttribute("zipCodes", zipCodeService.findAllZipCodes());
            return "locations";
        }

        @PostMapping("/location/createLocation")
        public String createLocation(@RequestParam String name,
                                     @RequestParam String streetAddress,
                                     @RequestParam int zipCodeId,
                                     Model model, HttpSession session) {
            User user = (User) session.getAttribute("user");
            if (user == null) {
                return "redirect:/";
            }
            if (!user.hasRole(Role.ADMIN)) {
                return "redirect:/user/showUser-page";
            }
            Location location = new Location(0 , name, streetAddress, zipCodeId);
            try {
                locationService.createLocation(location);
            } catch (LocationException e) {
                model.addAttribute("error", e.getMessage());
                return showLocations(model, session);
            }
            return "redirect:/location/showLocations";
        }
    }

