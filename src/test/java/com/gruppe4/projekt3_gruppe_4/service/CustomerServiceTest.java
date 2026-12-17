package com.gruppe4.projekt3_gruppe_4.service;

import com.gruppe4.projekt3_gruppe_4.exceptions.CustomerException;
import com.gruppe4.projekt3_gruppe_4.model.Customer;
import com.gruppe4.projekt3_gruppe_4.repository.ContractRepo;
import com.gruppe4.projekt3_gruppe_4.repository.CustomerRepo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {
    @Mock private CustomerRepo customerRepo;
    @Mock private ZipCodeService zipCodeService;
    @Mock private ContractRepo contractRepo;
    @InjectMocks private CustomerService customerService;

    // Ansvarlig: Aleni Agami
    @Test
    void shouldRejectArchiveWithContracts() {
        Customer customer = validCustomer();
        customer.setId(5);
        when(contractRepo.hasContractsForCustomer(5)).thenReturn(true);

        CustomerException exception = assertThrows(CustomerException.class,
                () -> customerService.archiveCustomer(customer));

        assertEquals("This customer has a contract and cannot be archived.", exception.getMessage());
        assertEquals("Test", customer.getFirstName());
        assertEquals("test@example.invalid", customer.getEmail());
        verify(customerRepo, never()).update(any());
    }

    // Ansvarlig: Aleni Agami
    private Customer validCustomer() {
        return new Customer("Test", "Customer", "test@example.invalid",
                "12345678", "Test Street 1", 1);
    }
}
