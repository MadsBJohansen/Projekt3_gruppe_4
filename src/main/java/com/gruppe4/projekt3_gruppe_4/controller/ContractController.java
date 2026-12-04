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
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
public class ContractController {
    private final ContractService contractService;
    private final CarService carService;
    private final CustomerService customerService;
    private final LocationService locationService;

    public ContractController(ContractService contractService, CarService carService, CustomerService customerService, LocationService locationService) {
        this.contractService = contractService;
        this.carService = carService;
        this.customerService = customerService;
        this.locationService = locationService;
    }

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
        model.addAttribute("canSetCarStatus", contractService.canSetCarStatus(contract));


        return "contract";
    }

    @GetMapping("/contract/showCreateContract")
    public String showCreateContract(Model model, HttpSession session){

        if(session.getAttribute("user") == null){
            return "redirect:/";
        }

        model.addAttribute("contract", new Contract());
        return "createContract";
    }

    @GetMapping("/contract/showContracts")
    public String showContracts(Model model, HttpSession session){
        if(session.getAttribute("user") == null){
            return "redirect:/";
        }

        model.addAttribute("contracts", contractService.findContractsOrderedByStatus());
        model.addAttribute("cars", carService.findAllCars());
        model.addAttribute("customers", customerService.findAllCustomers());
        model.addAttribute("contract", new Contract());
        model.addAttribute("locations", locationService.findAllLocations());
        return "contracts";
    }

    @PostMapping("/contract/createContract")
    public String createContract(@ModelAttribute Contract contract, Model model, HttpSession session){

        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/";
        }
        if (!user.hasRole(Role.DATA_REGISTRATION)) {
            model.addAttribute("error", "Only Data Registration can create new contracts");
            return showContracts(model, session);
        }
        contract.setUserId(user.getId());
        try {
            contractService.createContract(contract);
        } catch (ContractException e) {
            model.addAttribute("error", e.getMessage());
            return showContracts(model, session);
        }

        return "redirect:/contract/showContracts";
    }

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
        } catch (ContractException e) {
            model.addAttribute("error", e.getMessage());
            return showContract(id, model, session);
        }

        return "redirect:/contract/" + id + "/showContract";
    }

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
        contractService.cancelContract(id);
        return "redirect:/contract/showContracts";

    }

    @PostMapping("/contract/changeContractStatus")
    public String changeContractStatus(Model model,
                                       @RequestParam CarStatus status,
                                       @RequestParam int contractId,
                                       HttpSession session){

        if(session.getAttribute("user") == null){
            return "redirect:/";
        }

        try {
            Contract contract = contractService.findById(contractId);
            contractService.changeContractStatus(contract, status);
            return "redirect:/contract/" + contractId + "/showContract";

        } catch (ContractException e) {
            model.addAttribute("error", e.getMessage());
            return showContract(contractId, model, session);
        }
    }

    @PostMapping("/contract/updateContract")
    public String updateContract(@ModelAttribute("contractUpdate") Contract contract,
                                 BindingResult bindingResult, Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/";
        }
        if (bindingResult.hasFieldErrors("id") || contract.getId() <= 0) {
            return "redirect:/contract/showContracts";
        }
        if (!user.hasRole(Role.DATA_REGISTRATION)) {
            model.addAttribute("error", "Only Data Registration can edit contracts.");
            return showContract(contract.getId(), model, session);
        }
        if (bindingResult.hasErrors()) {
            model.addAttribute("error", "Check the car, location, start date, and period.");
            return showContract(contract.getId(), model, session);
        }

        try {
            contractService.updateContract(contract);
            model.addAttribute("success", "Contract updated.");
        } catch (ContractException e) {
            model.addAttribute("error", e.getMessage());
        }

        return showContract(contract.getId(), model, session);
    }



}
