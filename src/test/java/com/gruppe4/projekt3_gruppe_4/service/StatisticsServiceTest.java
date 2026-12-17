package com.gruppe4.projekt3_gruppe_4.service;

import com.gruppe4.projekt3_gruppe_4.model.Contract;
import com.gruppe4.projekt3_gruppe_4.repository.CarRepo;
import com.gruppe4.projekt3_gruppe_4.repository.ContractRepo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StatisticsServiceTest {

    @Mock
    private CarRepo carRepo;

    @Mock
    private ContractRepo contractRepo;

    @Mock
    private ContractService contractService;

    // Ansvarlig: Aleni Agami
    @Test
    void shouldSumActiveMonthlyPrices() {
        // Arrange
        StatisticsService statisticsService =
                new StatisticsService(carRepo, contractRepo, contractService);

        Contract first = new Contract();
        first.setStartDate(LocalDate.now().minusMonths(1));
        first.setPeriod(6);
        first.setMonthlyPrice(new BigDecimal("2000.00"));

        Contract second = new Contract();
        second.setStartDate(LocalDate.now().minusMonths(1));
        second.setPeriod(6);
        second.setMonthlyPrice(new BigDecimal("2500.00"));

        Contract upcoming = new Contract();
        upcoming.setStartDate(LocalDate.now().plusMonths(1));
        upcoming.setPeriod(6);
        upcoming.setMonthlyPrice(new BigDecimal("3000.00"));

        when(contractRepo.findAllContracts())
                .thenReturn(List.of(first, second, upcoming));

        // Act
        BigDecimal total = statisticsService.getTotalMonthlyPriceOfRentedCars();

        // Assert
        assertEquals(new BigDecimal("4500.00"), total);
    }
}
