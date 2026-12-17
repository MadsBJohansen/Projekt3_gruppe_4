package com.gruppe4.projekt3_gruppe_4.service;

import com.gruppe4.projekt3_gruppe_4.enums.CarStatus;
import com.gruppe4.projekt3_gruppe_4.model.Car;
import com.gruppe4.projekt3_gruppe_4.model.Contract;
import com.gruppe4.projekt3_gruppe_4.repository.CarRepo;
import com.gruppe4.projekt3_gruppe_4.repository.ContractRepo;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;


@Service
public class StatisticsService {
    private final CarRepo carRepo;
    private final ContractRepo contractRepo;
    private final ContractService contractService;

    // Ansvarlige: GC, MJ
    public StatisticsService(CarRepo carRepo, ContractRepo contractRepo, ContractService contractService) {
        this.carRepo = carRepo;
        this.contractRepo = contractRepo;
        this.contractService = contractService;
    }

    // Ansvarlig: GC
    public List<Car> getCarsByStatus(String status) {
        return carRepo.findCarsByStatus(status);
    }

    // Ansvarlig: GC
    public int getCarCountPerStatus(CarStatus status) {
        return carRepo.countCarsByStatus(status.name());
    }

    // Ansvarlig: GC
    public List<Car> getAllCars() {
        return carRepo.findAllCars();
    }

    // Sum of the monthly price of all active contracts = the income per month right now.
    // Ansvarlig: GC
    public BigDecimal getTotalMonthlyPriceOfRentedCars() {
        BigDecimal total = BigDecimal.ZERO;
        for (Contract c : contractRepo.findAllContracts()) {
            if (c.isActive()) {
                total = total.add(c.getMonthlyPrice());
            }
        }
        return total;
    }


    // Ansvarlig: GC
    public int getTotalCarCount() {
        return getAllCars().size();
    }


    // Revenue is monthly price * period for every completed contract.
    // Canceled and ongoing contracts are not counted.
    // Ansvarlig: MJ
    public BigDecimal getTotalRevenue() {
        BigDecimal total = BigDecimal.ZERO;

        for (Contract contract : contractService.findAllCompletedContracts()) {
            BigDecimal period = BigDecimal.valueOf(contract.getPeriod());
            total = total.add(contract.getMonthlyPrice().multiply(period));
        }
        return total;
    }
}