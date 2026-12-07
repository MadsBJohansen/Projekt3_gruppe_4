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
import static org.mockito.ArgumentMatchers.anyInt;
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
    void shouldRejectUnavailableCar() {
        Contract contract = validContract();
        when(contractRepo.hasOverlappingContract(contract.getCarId(), contract.getId(),
                contract.getStartDate(), contract.getContractEndDate())).thenReturn(true);

        assertRejected(contract, "The car is not available in this period");

        verify(contractRepo, never()).saveContract(contract);
        verify(carService, never()).changeStatus(contract.getCarId(), CarStatus.RENTED);
    }

    @Test
    void shouldRejectReturnOnOlderContract() {
        Contract oldContract = validContract();
        oldContract.setId(4);
        oldContract.setStartDate(LocalDate.now().minusMonths(1));
        int carId = oldContract.getCarId();
        Car car = new Car();
        car.setMileage(27000);

        when(contractRepo.findById(4)).thenReturn(oldContract);
        when(carService.findById(carId)).thenReturn(car);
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
        verify(carService).findById(carId);
        verifyNoMoreInteractions(carService);
    }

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
        when(contractRepo.findLatestContractId(carId)).thenReturn(4);
        when(contractRepo.registerReturn(eq(4), any(LocalDate.class), eq(28000),
                eq(carId), eq(contract.getStartDate()))).thenReturn(0);

        ContractException exception = assertThrows(
                ContractException.class, () -> contractService.registerReturn(4, 28000));

        assertEquals("The return could not be registered. Reload the contract and check its details.",
                exception.getMessage());
        verify(carService).findById(carId);
        verifyNoMoreInteractions(carService);
    }

    @Test
    void shouldNotReleaseCarWhenOlderContractIsCanceled() {
        Contract contract = pickupContract();
        contract.setStartDate(LocalDate.now().plusDays(1));
        when(contractRepo.findLatestContractId(contract.getCarId())).thenReturn(9);

        contractService.cancelContract(contract.getId());

        verifyNoInteractions(carService);
    }

    @Test
    void shouldSwitchToAvailableCarAndUpdateBothStatuses() {
        Contract savedContract = validContract();
        Contract update = contractUpdate(savedContract, 3);
        update.setCustomerId(99);
        update.setPeriod(12);
        Car newCar = new Car();
        newCar.setBasePrice(new BigDecimal("144000.00"));
        when(carService.getCurrentStatus(3)).thenReturn(CarStatus.AVAILABLE.name());
        when(carService.findById(3)).thenReturn(newCar);

        contractService.updateContract(update);

        assertEquals(savedContract.getCustomerId(), update.getCustomerId());
        assertEquals(0, new BigDecimal("1404.00").compareTo(update.getMonthlyPrice()));
        verify(contractRepo).updateContract(update);
        verify(carService).changeStatus(3, CarStatus.RENTED);
        verify(carService).changeStatus(savedContract.getCarId(), CarStatus.AVAILABLE);
    }

    @Test
    void shouldRejectSwitchToRentedCarWithoutChangingContractOrStatuses() {
        Contract update = contractUpdate(validContract(), 3);
        when(contractRepo.hasOverlappingContract(3, update.getId(),
                update.getStartDate(), update.getContractEndDate())).thenReturn(true);

        ContractException exception = assertThrows(
                ContractException.class, () -> contractService.updateContract(update));

        assertEquals("The car is not available in this period", exception.getMessage());
        verify(contractRepo, never()).updateContract(any());
        verify(carService, never()).changeStatus(anyInt(), any());
    }

    @Test
    void shouldRejectEditingCompletedContract() {
        Contract savedContract = validContract();
        savedContract.setCarReturnDate(LocalDate.now());
        Contract update = contractUpdate(savedContract, 3);

        ContractException exception = assertThrows(
                ContractException.class, () -> contractService.updateContract(update));

        assertEquals("Completed or canceled contracts cannot be edited.", exception.getMessage());
        verify(contractRepo, never()).updateContract(any());
        verifyNoInteractions(carService);
    }

    @Test
    void shouldKeepAgreedPriceAndCarStatusWhenEditingLocationAndStartDate() {
        Contract savedContract = validContract();
        savedContract.setMonthlyPrice(new BigDecimal("1250.00"));
        Contract update = contractUpdate(savedContract, savedContract.getCarId());
        when(carService.getCurrentStatus(update.getCarId())).thenReturn(CarStatus.RENTED.name());
        update.setLocationId(2);
        update.setStartDate(savedContract.getStartDate().plusDays(1));

        contractService.updateContract(update);

        assertEquals(savedContract.getMonthlyPrice(), update.getMonthlyPrice());
        verify(contractRepo).updateContract(update);
        verify(contractRepo).hasOverlappingContract(update.getCarId(), update.getId(),
                update.getStartDate(), update.getContractEndDate());
        verify(carService, never()).changeStatus(anyInt(), any());
    }

    private Contract contractUpdate(Contract savedContract, int carId) {
        savedContract.setId(8);
        Contract update = validContract();
        update.setId(8);
        update.setCarId(carId);
        when(contractRepo.findByIdForUpdate(8)).thenReturn(savedContract);
        return update;
    }

    private Contract pickupContract() {
        Contract contract = validContract();
        contract.setId(8);
        when(contractRepo.cancelContract(eq(8), any(LocalDateTime.class))).thenReturn(1);
        when(contractRepo.findByIdForUpdate(8)).thenReturn(contract);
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
