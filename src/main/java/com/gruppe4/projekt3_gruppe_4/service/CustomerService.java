package com.gruppe4.projekt3_gruppe_4.service;

import com.gruppe4.projekt3_gruppe_4.exceptions.CustomerException;
import com.gruppe4.projekt3_gruppe_4.model.Customer;
import com.gruppe4.projekt3_gruppe_4.repository.ContractRepo;
import com.gruppe4.projekt3_gruppe_4.repository.CustomerRepo;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CustomerService {
    private final CustomerRepo customerRepo;
    private final ZipCodeService zipCodeService;
    private final ContractRepo contractRepo;

    // Ansvarlige: Mads Johansen, Aleni Agami
    public CustomerService(CustomerRepo customerRepo, ZipCodeService zipCodeService, ContractRepo contractRepo) {
        this.customerRepo = customerRepo;
        this.zipCodeService = zipCodeService;
        this.contractRepo = contractRepo;
    }

    // Ansvarlig: Mads Johansen
    public Customer findById(int id){
        return customerRepo.findById(id);
    }

    // Ansvarlige: Mads Johansen, Aleni Agami
    public void createCustomer(Customer customer) throws CustomerException {
        if (doesEmailExist(customer.getEmail())){
            throw new CustomerException("Email already exists!");
        }

        try {
            customerRepo.saveCustomer(customer);
        } catch (DuplicateKeyException e) {
            throw new CustomerException("Email already exists!", e);
        } catch (DataIntegrityViolationException e) {
            throw new CustomerException("Check the customer details and zip code.", e);
        }
    }

    // Ansvarlig: Mads Johansen
    public boolean doesEmailExist(String email){
        return customerRepo.findByEmail(email) != null;
    }

    // Ansvarlig: Mads Johansen
    public Customer findByEmail(String email){
        return customerRepo.findByEmail(email);
    }

    // Ansvarlig: Mads Johansen
    public boolean doesZipCodeExist(String zipCode){
        return zipCodeService.findByZipCode(zipCode) == null;
    }

    // Ansvarlige: Rasmus Gøtze, Mads Johansen
    public List<Customer> findAllCustomers(){
        return customerRepo.findAllCustomers();
    }

    // Ansvarlig: Mads Johansen
    public List<Customer> findAllActiveCustomers() {
        List<Customer> activeCustomers = new ArrayList<>();
        for (Customer customer : customerRepo.findAllCustomers()){
            if(!customer.getFirstName().equals("DELETED") && !customer.getLastName().equals("DELETED")){
                activeCustomers.add(customer);
            }
        }
        return activeCustomers;
    }

    // Ansvarlig: Mads Johansen
    public List<Customer> findAllDeletedCustomers() {
        List<Customer> deletedCustomers = new ArrayList<>();
        for (Customer customer : customerRepo.findAllCustomers()){
            if(customer.getFirstName().equals("DELETED") && customer.getLastName().equals("DELETED")){
                deletedCustomers.add(customer);
            }
        }
        return deletedCustomers;
    }

    // Ansvarlige: Mads Johansen, Aleni Agami
    public void updateCustomer(Customer customer){
        try {
            customerRepo.update(customer);
        } catch (DuplicateKeyException e) {
            throw new CustomerException("Email already exists!", e);
        } catch (DataIntegrityViolationException e) {
            throw new CustomerException("Check the customer details and zip code.", e);
        }
    }

    // The customer is not deleted. The personal data is overwritten with "DELETED" instead.
    // The id is added to the email, so the email stays unique in the database.
    // Customers with contracts cannot be archived.
    // Ansvarlige: Mads Johansen, Gustav Clement, Aleni Agami
    public void archiveCustomer(Customer customer) {
        if (contractRepo.hasContractsForCustomer(customer.getId())) {
            throw new CustomerException("This customer has a contract and cannot be archived.");
        }

        customer.setFirstName("DELETED");
        customer.setLastName("DELETED");
        customer.setEmail("DELETED@" + customer.getId());
        customer.setPhoneNumber("DELETED");
        customer.setStreetAddress("");

        customerRepo.update(customer);
    }
}