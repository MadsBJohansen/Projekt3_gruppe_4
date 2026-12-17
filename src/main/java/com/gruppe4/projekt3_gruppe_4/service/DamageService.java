package com.gruppe4.projekt3_gruppe_4.service;
import com.gruppe4.projekt3_gruppe_4.enums.CarStatus;
import com.gruppe4.projekt3_gruppe_4.exceptions.DamageException;
import com.gruppe4.projekt3_gruppe_4.model.Contract;
import com.gruppe4.projekt3_gruppe_4.model.Damage;
import com.gruppe4.projekt3_gruppe_4.model.DamageReport;
import com.gruppe4.projekt3_gruppe_4.repository.ContractRepo;
import com.gruppe4.projekt3_gruppe_4.repository.DamageRepo;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class DamageService {
    private final DamageRepo damageRepo;
    private final ContractService contractService;
    private final ContractRepo contractRepo;
    private final CarService carService;


    // Ansvarlige: Gustav Clement, Mads Johansen
    public DamageService(DamageRepo damageRepo,
                         ContractService contractService,
                         ContractRepo contractRepo,
                         CarService carService) {
        this.damageRepo = damageRepo;
        this.contractService = contractService;
        this.contractRepo = contractRepo;
        this.carService = carService;
    }

    // Ansvarlige: Gustav Clement, Aleni Agami, Mads Johansen
    @Transactional
    public int createDamageReport(int contractId, int userId) {
        Contract contract = contractRepo.findById(contractId);
        if (contract == null ||!contractService.isReadyForDamageReport(contract)) {
            throw new DamageException("Contract has not ended");
        }

        // A contract can only have one damage report.
        // If it already exists, the existing report is used instead of creating a new one.
        DamageReport existing = damageRepo.findReportByContractId(contractId);
        if (existing != null) {
            return existing.getId();
        }
        DamageReport damageReport = new DamageReport(contractId, userId, LocalDate.now());
        try {
            return damageRepo.saveReport(damageReport);
        } catch (DataIntegrityViolationException e) {
            throw new DamageException("The damage report could not be created. Check the contract.", e);
        }
    }

    // Ansvarlige: Gustav Clement, Aleni Agami
    public void addDamage(Damage damage) {

        if (damage.getRepairCost() == null || damage.getRepairCost().compareTo(BigDecimal.ZERO) <= 0) {
            throw new DamageException("Repair cost must be greater than 0");
        }
        try {
            damageRepo.saveDamage(damage);
        } catch (DataIntegrityViolationException e) {
            throw new DamageException("Check the damage description and repair cost.", e);
        }
    }

    // Ansvarlig: Gustav Clement
    public DamageReport findReportByContractId(int contractId) {
        return damageRepo.findReportByContractId(contractId);
    }

    // Ansvarlig: Gustav Clement
    public DamageReport findReportByReportId(int reportId) {
        return damageRepo.findReportByReportId(reportId);
    }

    // Ansvarlig: Gustav Clement
    public List<Damage> findDamagesByReportId(int reportId) {
        return damageRepo.findDamagesByReportId(reportId);
    }

    // Ansvarlig: Gustav Clement
    public List<DamageReport> findAllReports() {
        return damageRepo.findAllReports();
    }

    // Ansvarlig: Gustav Clement
    public BigDecimal calculateTotalCost(int reportId) {
        BigDecimal total = BigDecimal.ZERO;
        for (Damage d: findDamagesByReportId(reportId)) {
            total = total.add(d.getRepairCost());
        }
        return total;
    }

    // A finished report with damage sends the car to repair.
    // Both updates are saved together or not at all.
    // Ansvarlige: Gustav Clement, Mads Johansen
    @Transactional
    public void finishReport(int reportId) {
        if (hasDamages(reportId)) {
            DamageReport report = damageRepo.findReportByReportId(reportId);
            Contract contract = contractRepo.findById(report.getContractId());
            carService.changeStatus(contract.getCarId(), CarStatus.UNDER_REPAIR);
        }
        damageRepo.finishReport(reportId);
    }

    // Ansvarlig: Gustav Clement
    public void deleteDamage(int damageId) {
        damageRepo.deleteDamage(damageId);
    }
    // Total repair cost of all damage reports from the last month (including the date one month ago).
    // Ansvarlig: Gustav Clement
    public BigDecimal getTotalDamageCostLastMonth() {
        LocalDate fromDate = LocalDate.now().minusMonths(1);
        BigDecimal total = BigDecimal.ZERO;

        for (DamageReport report : damageRepo.findAllReports()) {
            if (!report.getReportDate().isBefore(fromDate)) {
                total = total.add(calculateTotalCost(report.getId()));
            }
        }
        return total;
    }

    // Ansvarlig: Gustav Clement
    public boolean hasDamages(int reportId) {
        return !damageRepo.findDamagesByReportId(reportId).isEmpty();
    }
}