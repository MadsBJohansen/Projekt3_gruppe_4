package com.gruppe4.projekt3_gruppe_4.controller;

import com.gruppe4.projekt3_gruppe_4.enums.CarStatus;
import com.gruppe4.projekt3_gruppe_4.exceptions.ContractException;
import com.gruppe4.projekt3_gruppe_4.enums.Role;
import com.gruppe4.projekt3_gruppe_4.model.Contract;
import com.gruppe4.projekt3_gruppe_4.model.User;
import com.gruppe4.projekt3_gruppe_4.service.CarService;
import com.gruppe4.projekt3_gruppe_4.service.ContractService;
import com.gruppe4.projekt3_gruppe_4.service.CustomerService;
import com.gruppe4.projekt3_gruppe_4.service.LocationService;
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
public class ContractController {
    private final ContractService contractService;
    private final CarService carService;
    private final CustomerService customerService;
    private final LocationService locationService;

    // Ansvarlige: Rasmus Gøtze, Mads Johansen
    public ContractController(ContractService contractService, CarService carService, CustomerService customerService, LocationService locationService) {
        this.contractService = contractService;
        this.carService = carService;
        this.customerService = customerService;
        this.locationService = locationService;
    }

    // Ansvarlige: Mads Johansen, Aleni Agami, Gustav Clement
    @GetMapping("/contract/{id}/showContract")
    public String showContract(@PathVariable int id,
                               Model model,
                               HttpSession session){

        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/";
        }

        Contract contract = contractService.findById(id);
        boolean canEditContract = user.hasRole(Role.DATA_REGISTRATION)
                && contractService.canEditContract(contract);
        model.addAttribute("canEditContract", canEditContract);
        model.addAttribute("canCancel", contractService.canCancel(contract));
        model.addAttribute("canRegisterReturn", contractService.canRegisterReturn(contract));
        model.addAttribute("contract", contract);
        model.addAttribute("car", carService.findById(contract.getCarId()));
        model.addAttribute("customer", customerService.findById(contract.getCustomerId()));
        model.addAttribute("location", locationService.findById(contract.getLocationId()));
        if (canEditContract) {
            model.addAttribute("cars", carService.findAllCars());
            model.addAttribute("locations", locationService.findAllLocations());
        }

        return "contract";
    }

    // Ansvarlige: Rasmus Gøtze, Mads Johansen, Aleni Agami, Gustav Clement
    @GetMapping("/contract/showContracts")
    public String showContracts(@RequestParam(required = false, defaultValue = "") String contractStatus, Model model, HttpSession session){
        if(session.getAttribute("user") == null){
            return "redirect:/";
        }

        model.addAttribute("contracts", contractService.findContractsOrderedByStatus());
        model.addAttribute("cars", carService.findAllCars());
        model.addAttribute("customers", customerService.findAllActiveCustomers());
        model.addAttribute("contract", new Contract());
        model.addAttribute("locations", locationService.findAllLocations());

        //Contracts by status
        if (contractStatus.equals("Active")){
            model.addAttribute("contracts",contractService.findAllActiveContracts());
        } else if (contractStatus.equals("Completed")) {
            model.addAttribute("contracts",contractService.findAllCompletedContracts());
        } else if (contractStatus.equals("Canceled")) {
            model.addAttribute("contracts", contractService.findAllCanceledContracts());
        } else if (contractStatus.equals("Upcoming")) {
            model.addAttribute("contracts", contractService.findAllUpcomingContracts());
        } else {
            model.addAttribute("contracts",contractService.findContractsOrderedByStatus());
        }
        model.addAttribute("contractStatus", contractStatus);
        return "contracts";
    }

    // Ansvarlige: Rasmus Gøtze, Mads Johansen, Aleni Agami, Gustav Clement
    @PostMapping("/contract/createContract")
    public String createContract(@ModelAttribute Contract contract, Model model, HttpSession session){

        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/";
        }
        if (!user.hasRole(Role.DATA_REGISTRATION)) {
            model.addAttribute("error", "Only Data Registration can create new contracts");
            return showContracts("", model, session);
        }
        contract.setUserId(user.getId());
        try {
            contractService.createContract(contract);
        } catch (ContractException | CarException e) {
            model.addAttribute("error", e.getMessage());
            return showContracts("", model, session);
        }

        return "redirect:/contract/showContracts";
    }

    // Ansvarlig: Aleni Agami
    @PostMapping("/contract/registerReturn")
    public String registerReturn(@RequestParam int id,
                                 @RequestParam int returnMileage,
                                 HttpSession session,
                                 Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/";
        }
        if (!user.hasRole(Role.DATA_REGISTRATION)) {
            model.addAttribute("error", "Only Data Registration can register returns");
            return showContract(id, model, session);
        }

        try {
            contractService.registerReturn(id, returnMileage);
        } catch (ContractException | CarException e) {
            model.addAttribute("error", e.getMessage());
            return showContract(id, model, session);
        }

        return "redirect:/contract/" + id + "/showContract";
    }

    // Ansvarlige: Rasmus Gøtze, Mads Johansen, Gustav Clement, Aleni Agami
    @PostMapping("/contract/cancelContract")
    public String cancelContract(@RequestParam int id, HttpSession session, Model model){
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/";
        }
        if (!user.hasRole(Role.DATA_REGISTRATION)) {
            model.addAttribute("error", "Only Data Registration can cancel contracts");
            return showContract(id, model, session);
        }
        try {
            contractService.cancelContract(id);
        } catch (ContractException | CarException e) {
            model.addAttribute("error", e.getMessage());
            return showContract(id, model, session);
        }
        return "redirect:/contract/showContracts";

    }

    // Ansvarlige: Mads Johansen, Aleni Agami
    @PostMapping("/contract/updateContract")
    public String updateContract(@ModelAttribute("contractUpdate") Contract contract,
                                 Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/";
        }
        if (contract.getId() <= 0) {
            model.addAttribute("error", "Choose a valid contract.");
            return showContracts("", model, session);
        }
        if (!user.hasRole(Role.DATA_REGISTRATION)) {
            model.addAttribute("error", "Only Data Registration can edit contracts.");
            return showContract(contract.getId(), model, session);
        }

        try {
            contractService.updateContract(contract);
            model.addAttribute("success", "Contract updated.");
        } catch (ContractException | CarException e) {
            model.addAttribute("error", e.getMessage());
        }

        return showContract(contract.getId(), model, session);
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
        return showContracts("", model, session);
    }

    //Handles wrong data fx, if a row is unique key and already exists or searching for a carId that doesn't exists.
    // Ansvarlige: Aleni Agami, Mads Johansen
    @ExceptionHandler({
            EmptyResultDataAccessException.class,
            DataIntegrityViolationException.class
    })
    public String handleDataError(Model model, HttpSession session) {
        model.addAttribute("error", "The selected contract or related record could not be found or saved.");
        return showContracts("", model, session);
    }

    //Handles CarExceptions
    // Ansvarlig: Aleni Agami
    @ExceptionHandler(CarException.class)
    public String handleCarError(CarException e, Model model, HttpSession session) {
        model.addAttribute("error", e.getMessage());
        return showContracts("", model, session);
    }
}
