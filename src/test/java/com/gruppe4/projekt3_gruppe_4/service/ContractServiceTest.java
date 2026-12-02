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
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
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

    @BeforeEach
    void setUp() {
        contractService = new ContractService(contractRepo, damageRepo, carService);
    }

    @Test
    void shouldCreateAvailableContractWithCalculatedMonthlyPrice() {
        Contract contract = validContract();
        Car car = new Car();
        car.setBasePrice(new BigDecimal("144000.00"));
        when(carService.getCurrentStatus(contract.getCarId())).thenReturn("AVAILABLE");
        when(carService.findById(contract.getCarId())).thenReturn(car);

        contractService.createContract(contract);

        assertEquals(0, new BigDecimal("1560.00").compareTo(contract.getMonthlyPrice()));
        verify(contractRepo).saveContract(contract);
        verify(carService).changeStatus(contract.getCarId(), CarStatus.RENTED);
    }

    @Test
    void shouldRejectMissingCustomer() {
        Contract contract = validContract();
        contract.setCustomerId(0);

        assertRejected(contract, "A customer must be chosen");
        verifyNoInteractions(carService);
    }

    @Test
    void shouldRejectMissingCar() {
        Contract contract = validContract();
        contract.setCarId(0);

        assertRejected(contract, "A car must be chosen");
        verifyNoInteractions(carService);
    }

    @Test
    void shouldRejectMissingLocation() {
        Contract contract = validContract();
        contract.setLocationId(0);

        assertRejected(contract, "A location must be chosen");
        verifyNoInteractions(carService);
    }

    @Test
    void shouldRejectMissingUser() {
        Contract contract = validContract();
        contract.setUserId(0);

        assertRejected(contract, "Must be logged in");
        verifyNoInteractions(carService);
    }

    @Test
    void shouldRejectMissingStartDate() {
        Contract contract = validContract();
        contract.setStartDate(null);

        assertRejected(contract, "Start date is required");
        verifyNoInteractions(carService);
    }

    @Test
    void shouldRejectUnsupportedPeriod() {
        Contract contract = validContract();
        contract.setPeriod(9);

        assertRejected(contract, "Period must be 3, 6 or 12 months");
        verifyNoInteractions(carService);
    }

    @Test
    void shouldUseCalculatedPriceEvenWhenMonthlyPriceIsSubmitted() {
        Contract contract = validContract();
        contract.setMonthlyPrice(new BigDecimal("-0.01"));
        Car car = new Car();
        car.setBasePrice(new BigDecimal("480000.00"));
        when(carService.getCurrentStatus(contract.getCarId())).thenReturn("AVAILABLE");
        when(carService.findById(contract.getCarId())).thenReturn(car);

        contractService.createContract(contract);

        assertEquals(0, new BigDecimal("5200.00").compareTo(contract.getMonthlyPrice()));
        verify(contractRepo).saveContract(contract);
    }

    @Test
    void shouldRejectUnavailableCar() {
        Contract contract = validContract();
        when(carService.getCurrentStatus(contract.getCarId())).thenReturn("RENTED");

        assertRejected(contract, "The car is not available");

        verify(contractRepo, never()).saveContract(contract);
        verify(carService, never()).changeStatus(contract.getCarId(), CarStatus.RENTED);
    }

    @Test
    void shouldRejectReturnOnOlderContract() {
        Contract oldContract = validContract();
        oldContract.setId(4);
        int carId = oldContract.getCarId();

        when(contractRepo.findById(4)).thenReturn(oldContract);
        when(contractRepo.findLatestContractId(carId)).thenReturn(8);

        ContractException exception = assertThrows(
                ContractException.class,
                () -> contractService.registerReturn(4, 28000)
        );

        assertEquals("A return can only be registered on the car's latest contract.",
                exception.getMessage());
        verify(contractRepo).findById(4);
        verify(contractRepo).findLatestContractId(carId);
        verifyNoMoreInteractions(contractRepo);
        verifyNoInteractions(carService);
    }

    @Test
    void shouldMakeCarAvailableWhenLatestPickupIsCanceled() {
        Contract contract = pickupContract();
        int carId = contract.getCarId();
        when(contractRepo.findLatestContractId(carId)).thenReturn(contract.getId());
        when(carService.getCurrentStatus(carId)).thenReturn(CarStatus.READY_FOR_PICKUP.name());

        contractService.cancelContract(contract.getId());

        verify(contractRepo).hasOtherOpenContract(carId, contract.getId());
        verify(carService).changeStatus(carId, CarStatus.AVAILABLE);
    }

    @Test
    void shouldNotReleaseCarWhenOlderContractIsCanceled() {
        Contract contract = pickupContract();
        when(contractRepo.findLatestContractId(contract.getCarId())).thenReturn(9);

        contractService.cancelContract(contract.getId());

        verifyNoInteractions(carService);
    }

    @Test
    void shouldNotReleaseCarWithAnotherOpenContract() {
        Contract contract = pickupContract();
        int carId = contract.getCarId();
        when(contractRepo.findLatestContractId(carId)).thenReturn(contract.getId());
        when(carService.getCurrentStatus(carId)).thenReturn(CarStatus.READY_FOR_PICKUP.name());
        when(contractRepo.hasOtherOpenContract(carId, contract.getId())).thenReturn(true);

        contractService.cancelContract(contract.getId());

        verify(carService, never()).changeStatus(carId, CarStatus.AVAILABLE);
    }

    @Test
    void shouldNotReleaseRentedCarWhenContractIsCanceled() {
        Contract contract = pickupContract();
        int carId = contract.getCarId();
        when(contractRepo.findLatestContractId(carId)).thenReturn(contract.getId());
        when(carService.getCurrentStatus(carId)).thenReturn(CarStatus.RENTED.name());

        contractService.cancelContract(contract.getId());

        verify(carService, never()).changeStatus(carId, CarStatus.AVAILABLE);
    }

    @Test
    void shouldNotChangeCarWhenCancellationWasAlreadyRecorded() {
        when(contractRepo.cancelContract(eq(8), any(LocalDateTime.class))).thenReturn(0);

        contractService.cancelContract(8);

        verify(contractRepo, never()).findById(8);
        verifyNoInteractions(carService);
    }

    private Contract pickupContract() {
        Contract contract = validContract();
        contract.setId(8);
        when(contractRepo.cancelContract(eq(8), any(LocalDateTime.class))).thenReturn(1);
        when(contractRepo.findById(8)).thenReturn(contract);
        return contract;
    }

    private void assertRejected(Contract contract, String expectedMessage) {
        ContractException exception = assertThrows(
                ContractException.class,
                () -> contractService.createContract(contract)
        );

        assertEquals(expectedMessage, exception.getMessage());
        verify(contractRepo, never()).saveContract(contract);
    }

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
