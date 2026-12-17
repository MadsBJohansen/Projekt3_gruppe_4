package com.gruppe4.projekt3_gruppe_4.service;

import com.gruppe4.projekt3_gruppe_4.enums.CarStatus;
import com.gruppe4.projekt3_gruppe_4.exceptions.ContractException;
import com.gruppe4.projekt3_gruppe_4.model.Car;
import com.gruppe4.projekt3_gruppe_4.model.Contract;
import com.gruppe4.projekt3_gruppe_4.repository.ContractRepo;
import com.gruppe4.projekt3_gruppe_4.repository.DamageRepo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ContractServiceTest {

    @Mock
    private ContractRepo contractRepo;

    @Mock
    private DamageRepo damageRepo;

    @Mock
    private CarService carService;

    private ContractService contractService;

    // Ansvarlig: Aleni Agami
    @BeforeEach
    void setUp() {
        contractService = new ContractService(contractRepo, damageRepo, carService);
    }

    // Ansvarlig: Aleni Agami
    @Test
    void shouldCreateAvailableContractWithCalculatedMonthlyPrice() {
        Contract contract = validContract();
        contract.setMonthlyPrice(new BigDecimal("-0.01"));
        Car car = new Car();
        car.setBasePrice(new BigDecimal("144000.00"));
        when(carService.getCurrentStatus(contract.getCarId())).thenReturn("AVAILABLE");
        when(carService.findById(contract.getCarId())).thenReturn(car);

        contractService.createContract(contract);

        assertEquals(0, new BigDecimal("1482.00").compareTo(contract.getMonthlyPrice()));
        verify(contractRepo).saveContract(contract);
        verify(carService).changeStatus(contract.getCarId(), CarStatus.RENTED);
    }

    // Ansvarlige: Aleni Agami, Rasmus Gøtze
    @Test
    void shouldRejectUnavailableCar() {
        Contract contract = validContract();
        when(contractRepo.hasOverlappingContract(contract.getCarId(), contract.getId(),
                contract.getStartDate(), contract.getContractEndDate())).thenReturn(true);

        assertRejected(contract, "The car is not available in this period");

        verify(contractRepo, never()).saveContract(contract);
        verify(carService, never()).changeStatus(contract.getCarId(), CarStatus.RENTED);
    }

    // Ansvarlige: Aleni Agami, Rasmus Gøtze
    @Test
    void shouldLeaveCarUnchangedWhenReturnIsNotSaved() {
        Contract contract = validContract();
        contract.setId(4);
        contract.setStartDate(LocalDate.now().minusMonths(1));
        int carId = contract.getCarId();
        Car car = new Car();
        car.setMileage(27000);

        when(contractRepo.findById(4)).thenReturn(contract);
        when(carService.findById(carId)).thenReturn(car);
        when(contractRepo.registerReturn(eq(4), any(LocalDate.class), eq(28000),
                eq(carId), eq(contract.getStartDate()))).thenReturn(0);

        ContractException exception = assertThrows(
                ContractException.class, () -> contractService.registerReturn(4, 28000));

        assertEquals("The return could not be registered. Reload the contract and check its details.",
                exception.getMessage());
        verify(carService).findById(carId);
        verifyNoMoreInteractions(carService);
    }

    // Ansvarlig: Aleni Agami
    private void assertRejected(Contract contract, String expectedMessage) {
        ContractException exception = assertThrows(
                ContractException.class,
                () -> contractService.createContract(contract)
        );

        assertEquals(expectedMessage, exception.getMessage());
        verify(contractRepo, never()).saveContract(contract);
    }

    // Ansvarlig: Aleni Agami
    private Contract validContract() {
        Contract contract = new Contract();
        contract.setCustomerId(1);
        contract.setCarId(2);
        contract.setLocationId(1);
        contract.setUserId(4);
        contract.setStartDate(LocalDate.of(2026, 11, 27));
        contract.setPeriod(6);
        return contract;
    }
}
