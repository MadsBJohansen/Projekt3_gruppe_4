package com.gruppe4.projekt3_gruppe_4.service;

import com.gruppe4.projekt3_gruppe_4.enums.CarStatus;
import com.gruppe4.projekt3_gruppe_4.model.Car;
import com.gruppe4.projekt3_gruppe_4.model.Contract;
import com.gruppe4.projekt3_gruppe_4.repository.CarRepo;
import com.gruppe4.projekt3_gruppe_4.repository.ContractRepo;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class StatisticsService {
    private final CarRepo carRepo;
    private final ContractRepo contractRepo;
    private final ContractService contractService;

    public StatisticsService(CarRepo carRepo, ContractRepo contractRepo, ContractService contractService) {
        this.carRepo = carRepo;
        this.contractRepo = contractRepo;
        this.contractService = contractService;
    }

    public List<Car> getCarsByStatus(String status) {
        return carRepo.findCarsByStatus(status);
    }

    public int getCarCountPerStatus(CarStatus status) {
        return carRepo.countCarsByStatus(status.name());
    }

    public List<Car> getAllCars() {
        return carRepo.findAllCars();
    }

    // Sum of the monthly price of all active contracts = the income per month right now.
    public BigDecimal getTotalMonthlyPriceOfRentedCars() {
        BigDecimal total = BigDecimal.ZERO;
        for (Contract c : contractRepo.findAllContracts()) {
            if (c.isActive()) {
                total = total.add(c.getMonthlyPrice());
            }
        }
        return total;
    }

    public int getRentedCarCount() {
        return carRepo.countCarsByStatus(CarStatus.RENTED.name());
    }

    public int getTotalCarCount() {
        return getAllCars().size();
    }


    public List<Contract> getAllContracts(){
        return contractRepo.findAllContracts();
    }

    // Revenue is monthly price * period for every completed contract.
    // Canceled and ongoing contracts are not counted.
    public BigDecimal getTotalRevenue() {
        BigDecimal total = BigDecimal.ZERO;

        for (Contract contract : contractService.findAllCompletedContracts()) {
            BigDecimal period = BigDecimal.valueOf(contract.getPeriod());
            total = total.add(contract.getMonthlyPrice().multiply(period));
        }
        return total;
    }
}