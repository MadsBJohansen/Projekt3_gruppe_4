package com.gruppe4.projekt3_gruppe_4.service;

import com.gruppe4.projekt3_gruppe_4.enums.CarStatus;
import com.gruppe4.projekt3_gruppe_4.model.Car;
import com.gruppe4.projekt3_gruppe_4.model.Contract;
import com.gruppe4.projekt3_gruppe_4.repository.CarRepo;
import com.gruppe4.projekt3_gruppe_4.repository.ContractRepo;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
public class StatisticsService {
    private final CarRepo carRepo;
    private final ContractRepo contractRepo;
    
    public StatisticsService(CarRepo carRepo, ContractRepo contractRepo) {
        this.carRepo = carRepo;
        this.contractRepo = contractRepo;
    }

    public List<Car> getCarsByStatus(String status) {
        return carRepo.findCarsByStatus(status);
    }

    public Map<CarStatus, Integer> getCarCountPerStatus() {
        Map<CarStatus, Integer> result = new EnumMap<>(CarStatus.class);
        for (CarStatus status : CarStatus.values()) {
            result.put(status, carRepo.countCarsByStatus(status.name()));
        }
        return result;
    }

    public List<Car> getAllCars() {
        return carRepo.findAllCars();
    }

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

    public List<Contract> getActiveContracts(){
        List<Contract> activeContracts = new ArrayList<>();

        for (Contract contract : contractRepo.findAllContracts()){
            if (contract.getCarReturnDate() == null){
                activeContracts.add(contract);
            }
        }
        return activeContracts;
    }
}