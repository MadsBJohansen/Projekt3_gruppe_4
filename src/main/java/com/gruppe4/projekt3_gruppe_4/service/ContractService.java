package com.gruppe4.projekt3_gruppe_4.service;

import com.gruppe4.projekt3_gruppe_4.enums.CarStatus;
import com.gruppe4.projekt3_gruppe_4.exceptions.ContractException;
import com.gruppe4.projekt3_gruppe_4.model.Car;
import com.gruppe4.projekt3_gruppe_4.model.Contract;
import com.gruppe4.projekt3_gruppe_4.model.DamageReport;
import com.gruppe4.projekt3_gruppe_4.repository.ContractRepo;
import com.gruppe4.projekt3_gruppe_4.repository.DamageRepo;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static java.time.LocalDateTime.now;

@Service
public class ContractService {
    private final ContractRepo contractRepo;
    private final DamageRepo damageRepo;
    private final CarService carService;

    // Ansvarlige: Gustav Clement, Rasmus Gøtze, Aleni Agami, Mads Johansen
    public ContractService(ContractRepo contractRepo, DamageRepo damageRepo, CarService carService) {
        this.contractRepo = contractRepo;
        this.damageRepo = damageRepo;
        this.carService = carService;
    }

    // Ansvarlige: Gustav Clement, Rasmus Gøtze, Aleni Agami, Mads Johansen
    @Transactional
    public void createContract (Contract contract) {
        validateRequiredIds(contract);
        validateStartDate(contract);
        validatePeriod(contract);
        validateCarAvailability(contract);

        //Calculates monthly price with discount. (3 months = 0%, 6 months = 5%, 12 months = 10%)
        contract.setMonthlyPrice(calculateMonthlyPrice(contract.getCarId()).multiply(rateDiscount(contract)));

        try {
            contractRepo.saveContract(contract);
        } catch (DataIntegrityViolationException e) {
            throw new ContractException("Check the customer, car, location and contract details.", e);
        }
        //The contract-status will only change if the contract is starting within 4 months.
        if (contract.getStartDate().isBefore(LocalDate.now().plusMonths(contract.getRentedWithinMonths()))) {
            carService.changeStatus(contract.getCarId(), CarStatus.RENTED);
        }
    }

    // Ansvarlige: Gustav Clement, Rasmus Gøtze, Aleni Agami
    private void validateRequiredIds(Contract contract) {
        if (contract.getCustomerId() <= 0 ) {
            throw new ContractException("A customer must be chosen");
        }
        if (contract.getCarId() <= 0) {
            throw new ContractException("A car must be chosen");
        }
        if (contract.getLocationId() <= 0 ) {
            throw new ContractException("A location must be chosen");
        }
        if (contract.getUserId() <= 0 ) {
            throw new ContractException("Must be logged in");
        }
    }

    // Ansvarlige: Gustav Clement, Rasmus Gøtze, Aleni Agami
    private void validateStartDate(Contract contract) {
        if (contract.getStartDate() == null) {
            throw new ContractException("Start date is required");
        }
    }

    // Ansvarlige: Gustav Clement, Rasmus Gøtze, Aleni Agami
    private void validatePeriod(Contract contract) {
        if (contract.getPeriod() != 3
                && contract.getPeriod() != 6
                && contract.getPeriod() != 12) {
            throw new ContractException("Period must be 3, 6 or 12 months");
        }
    }

    // Ansvarlige: Gustav Clement, Rasmus Gøtze, Aleni Agami, Mads Johansen
    private void validateCarAvailability(Contract contract) {
        // Creation and editing must wait for each other when choosing the same car.
        carService.lockCar(contract.getCarId());
        // A sold or discharged car can never be rented again.
        // Otherwise the car is only blocked if another open contract overlaps the period.
        String status = carService.getCurrentStatus(contract.getCarId());
        if (CarStatus.SOLD.name().equals(status) || CarStatus.DISCHARGED.name().equals(status)
                || contractRepo.hasOverlappingContract(contract.getCarId(),
                contract.getId(),
                contract.getStartDate(),
                contract.getContractEndDate())) {
            throw new ContractException("The car is not available in this period");
        }
    }

    // Ansvarlig: Gustav Clement
    public LocalDate calculateEndDate(Contract contract) {
        int period = contract.getPeriod();
        LocalDate startDate = contract.getStartDate();
        return startDate.plusMonths(period);
    }

    // Ansvarlig: Gustav Clement
    public boolean isContractEnded(Contract contract) {
        return !calculateEndDate(contract).isAfter(LocalDate.now());
    }

    // Ansvarlig: Gustav Clement
    public List<Contract> findAllContracts () {
        return contractRepo.findAllContracts();
    }

    // Ansvarlige: Aleni Agami, Mads Johansen, Gustav Clement
    public List<Contract> findContractsOrderedByStatus() {
        List<Contract> contracts = new ArrayList<>(findAllContracts());
        contracts.sort(Comparator.comparingInt(this::contractStatusOrder));

        return contracts;
    }

    // Gives a contract a status order from 1-3.
    // 1 == active
    // 2 == returned
    // 3 == canceled
    // Ansvarlige: Aleni Agami, Mads Johansen
    public int contractStatusOrder(Contract contract) {
        if (contract.getCanceledAt() != null) {
            return 3;
        }
        if (contract.getCarReturnDate() != null) {
            return 2;
        }
        return 1;
    }

    // Ansvarlige: Gustav Clement, Mads Johansen
    public List<Contract> findAllEndedContracts() {
        List<Contract> endedContracts = new ArrayList<>();
        for (Contract c : findAllContracts()) {
            if (c.getCarReturnDate() != null) {
                endedContracts.add(c);
            }
        }
        return endedContracts;
    }



    // Returned contracts where the damage report is missing or not finished yet.
    // Ansvarlig: Gustav Clement
    public List<Contract> findPendingContracts() {
        List<Contract> result = new ArrayList<>();
        for (Contract c : findAllCompletedContracts()) {
            DamageReport report = damageRepo.findReportByContractId(c.getId());
            if (report == null || !report.isFinished()) {
                result.add(c);
            }
        }
        return result;
    }

    // Returned contracts where no damage report has been created yet.
    // Ansvarlig: Gustav Clement
    public List<Contract> findContractsWithoutReport() {
        List<Contract> result = new ArrayList<>();
        for (Contract c : findAllCompletedContracts()) {
            if (damageRepo.findReportByContractId(c.getId()) == null) {
                result.add(c);
            }
        }
        return result;
    }

    // Ansvarlige: Gustav Clement, Mads Johansen
    public Contract findById(int contractId) {
        return contractRepo.findById(contractId);
    }

    // A completed contract is returned and not canceled.
    // Ansvarlig: Mads Johansen
    public List<Contract> findAllCompletedContracts(){
        List<Contract> completedContracts = new ArrayList<>();
        for (Contract contract : findAllEndedContracts()){
            if (contract.getCanceledAt() == null){
                completedContracts.add(contract);
            }
        }
        return completedContracts;
    }

    // Ansvarlige: Aleni Agami, Gustav Clement, Mads Johansen, Rasmus Gøtze
    @Transactional
    public void registerReturn(int contractId, int returnMileage) {

        Contract contract = findById(contractId);
        Car car = carService.findById(contract.getCarId());
        if (!canRegisterReturn(contract)) {
            throw new ContractException("The rental has not started yet. Cancel the contract instead.");
        }
        if (returnMileage < car.getMileage()) {
            throw new ContractException("Return mileage cannot be less than current mileage");
        }

        int updated = contractRepo.registerReturn(
                contractId, LocalDate.now(), returnMileage, contract.getCarId(), contract.getStartDate()
        );

        // 0 rows updated means the contract was changed, canceled or returned by someone else in the meantime.
        if (updated == 0) {
            throw new ContractException("The return could not be registered. Reload the contract and check its details.");
        }

        carService.updateMileage(contract.getCarId(), returnMileage);
        carService.changeStatus(contract.getCarId(), CarStatus.RETURNED);
    }

    // Ansvarlige: Gustav Clement, Mads Johansen, Aleni Agami, Rasmus Gøtze
    @Transactional
    public void cancelContract(int id) {
        // Locks the contract, so it cannot be edited while it is being canceled.
        Contract contract = contractRepo.findByIdForUpdate(id);
        if (!canCancel(contract)) {
            throw new ContractException("Only contracts that have not started can be canceled");
        }

        contractRepo.cancelContract(id, now());

        int carId = contract.getCarId();
        // The car stays rented if another contract on the car starts within 4 months.
        if (!contractRepo.hasOtherContractStartingBefore(
                carId, id, LocalDate.now().plusMonths(contract.getRentedWithinMonths()))) {
            carService.changeStatus(carId, CarStatus.AVAILABLE);
        }
    }

    // The latest contract is the one with the newest start date on the car.
    // Ansvarlig: Aleni Agami
    public boolean isLatestContract(Contract contract) {
        Integer latestId = contractRepo.findLatestContractId(contract.getCarId());
        return latestId != null && latestId == contract.getId();
    }

    // Ansvarlig: Mads Johansen
    public BigDecimal calculateMonthlyPrice(int carId){
        Car car = carService.findById(carId);

        // The car is expected to be sold for
        // 70% of the base price,
        // 36 months after the car is bought.
        // Profit margin is 30%
        BigDecimal rate = new BigDecimal("0.3");
        BigDecimal totalMonthsOwned = new BigDecimal("36");
        BigDecimal basePriceMinusSalesPrice = car.getBasePrice().multiply(rate);
        BigDecimal profitMargin = new BigDecimal("1.3");
        BigDecimal monthlyCost = basePriceMinusSalesPrice.divide(totalMonthsOwned, 2, RoundingMode.HALF_UP);
        return monthlyCost.multiply(profitMargin);
    }

    // Ansvarlig: Mads Johansen
    public BigDecimal rateDiscount(Contract contract){

        if (contract.getPeriod() == 6){
            // 6 months 5% discount
            return new BigDecimal("0.95");

        } else if(contract.getPeriod() == 12) {
            // 12 months 10% discount
            return new BigDecimal("0.9");
        }
        return new BigDecimal("1");
    }

    // Ansvarlige: Mads Johansen, Aleni Agami, Rasmus Gøtze
    @Transactional
    public void updateContract(Contract contract) {
        // Locks the contract, so it cannot be canceled or returned while it is being edited.
        Contract savedContract = contractRepo.findByIdForUpdate(contract.getId());
        if (!canEditContract(savedContract)) {
            throw new ContractException("Completed or canceled contracts cannot be edited.");
        }

        // Customer and user cannot be changed, so the saved values are kept.
        contract.setCustomerId(savedContract.getCustomerId());
        contract.setUserId(savedContract.getUserId());
        validatePeriod(contract);
        validateRequiredIds(contract);
        validateStartDate(contract);

        int newCarId = contract.getCarId();
        int oldCarId = savedContract.getCarId();

        boolean carChanged = newCarId != oldCarId;
        boolean datesChanged = !contract.getStartDate().equals(savedContract.getStartDate())
                || contract.getPeriod() != savedContract.getPeriod();
        // Availability is only checked again if the car or the period has changed.
        if (carChanged || datesChanged) {
            validateCarAvailability(contract);
        }

        // The price is only calculated again if the car or the length of the period changes.
        // Otherwise the customer keeps the price from when the contract was made.
        if (carChanged || contract.getPeriod() != savedContract.getPeriod()) {
            contract.setMonthlyPrice(calculateMonthlyPrice(newCarId).multiply(rateDiscount(contract)));
        } else {
            contract.setMonthlyPrice(savedContract.getMonthlyPrice());
        }
        try {
            contractRepo.updateContract(contract);
        } catch (DataIntegrityViolationException e) {
            throw new ContractException("Check the customer, car, location and contract details.", e);
        }

        // New car: rented if the contract starts within 4 months.
        // Old car: available again if it has no other open contract.
        // Same car with new dates: rented if the new start date is within 4 months.
        boolean withinWindow = startsWithinRentedWindow(contract);
        if (carChanged) {
            if (withinWindow) {
                carService.changeStatus(newCarId, CarStatus.RENTED);
            }
            if (!contractRepo.hasOtherOpenContract(oldCarId, contract.getId())) {
                carService.changeStatus(oldCarId, CarStatus.AVAILABLE);
            }
        } else if (datesChanged && withinWindow
                && !CarStatus.RENTED.name().equals(carService.getCurrentStatus(newCarId))) {
            carService.changeStatus(newCarId, CarStatus.RENTED);
        }

    }

    // Ansvarlige: Aleni Agami, Rasmus Gøtze, Mads Johansen
    private boolean startsWithinRentedWindow(Contract contract) {
        return contract.getStartDate().isBefore(LocalDate.now().plusMonths(contract.getRentedWithinMonths()));
    }

    // Ansvarlige: Mads Johansen, Aleni Agami
    public boolean canEditContract(Contract contract) {
        return contract.getCarReturnDate() == null && contract.getCanceledAt() == null;
    }

    // Ansvarlig: Mads Johansen
    public List<Contract> findAllActiveContracts(){
        List<Contract> activeContracts = new ArrayList<>();

        for (Contract contract : contractRepo.findAllContracts()){
            if (contract.isActive()){
                activeContracts.add(contract);
            }
        }
        return activeContracts;
    }

    // Ansvarlig: Mads Johansen
    public int countAllActiveContracts(){
        return findAllActiveContracts().size();
    }

    // Ansvarlig: Mads Johansen
    public List<Contract> findAllCanceledContracts(){
        List<Contract> canceledContracts = new ArrayList<>();

        for (Contract contract : contractRepo.findAllContracts()){
            if (contract.getCanceledAt() != null){
                canceledContracts.add(contract);
            }
        }
        return canceledContracts;
    }

    // Ansvarlig: Gustav Clement
    public List<Contract> findAllUpcomingContracts() {
        List<Contract> upcoming = new ArrayList<>();
        for (Contract c : findAllContracts()) {
            if (isUpcoming(c)) {
                upcoming.add(c);
            }
        }
        upcoming.sort(Comparator.comparing(Contract::getStartDate));
        return upcoming;
    }

    // Ansvarlig: Gustav Clement
    public boolean canCancel(Contract c) {
        return c.getCanceledAt() == null
                && c.getCarReturnDate() == null
                && c.getStartDate().isAfter(LocalDate.now());
    }

    // Ansvarlig: Gustav Clement
    public boolean canRegisterReturn(Contract c) {
        return c.getCanceledAt() == null
                && c.getCarReturnDate() == null
                && !c.getStartDate().isAfter(LocalDate.now());
    }

    // Ansvarlig: Gustav Clement
    public boolean isUpcoming(Contract c) {
        return c.getCanceledAt() == null
                && c.getCarReturnDate() == null
                && c.getStartDate().isAfter(LocalDate.now());
    }

    // Ansvarlig: Gustav Clement
    public boolean isReadyForDamageReport(Contract c) {
        return c.getCarReturnDate() != null && c.getCanceledAt() == null;
    }

    // The current contract is the open contract with the earliest start date on the car.
    // Returns null if the car has no open contracts.
    // Ansvarlige: Gustav Clement, Rasmus Gøtze
    public Contract findCurrentContract(int carId) {
        Integer currentId = contractRepo.findCurrentContractId(carId);
        if (currentId == null) {
            return null;
        }
        return findById(currentId);
    }

    // Ansvarlig: Mads Johansen
    public List<Contract> findAllCarContracts(int carId){
        return contractRepo.findAllCarContracts(carId);
    }
}
