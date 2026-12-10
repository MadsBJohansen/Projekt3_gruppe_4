package com.gruppe4.projekt3_gruppe_4.service;
import com.gruppe4.projekt3_gruppe_4.model.Contract;
import com.gruppe4.projekt3_gruppe_4.model.Damage;
import com.gruppe4.projekt3_gruppe_4.model.DamageReport;
import com.gruppe4.projekt3_gruppe_4.repository.ContractRepo;
import com.gruppe4.projekt3_gruppe_4.repository.DamageRepo;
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


    public DamageService(DamageRepo damageRepo,
                         ContractService contractService,
                         ContractRepo contractRepo) {
        this.damageRepo = damageRepo;
        this.contractService = contractService;
        this.contractRepo = contractRepo;
    }

    @Transactional
    public int createDamageReport(int contractId, int userId) {
        Contract contract = contractRepo.findById(contractId);
        if (contract == null ||!contractService.isReadyForDamageReport(contract)) {
            throw new IllegalStateException("Contract has not ended");
        }

        DamageReport existing = damageRepo.findReportByContractId(contractId);
        if (existing != null) {
            return existing.getId();
        }
        DamageReport damageReport = new DamageReport(contractId, userId, LocalDate.now());
        return damageRepo.saveReport(damageReport);
    }

    public void addDamage(Damage damage) {

        if (damage.getRepairCost() == null || damage.getRepairCost().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Repair cost must be greater that 0");
        }
        damageRepo.saveDamage(damage);
    }

    public DamageReport findReportByContractId(int contractId) {
        return damageRepo.findReportByContractId(contractId);
    }

    public DamageReport findReportByReportId(int reportId) {
        return damageRepo.findReportByReportId(reportId);
    }

    public List<Damage> findDamagesByReportId(int reportId) {
        return damageRepo.findDamagesByReportId(reportId);
    }

    public List<DamageReport> findAllReports() {
        return damageRepo.findAllReports();
    }

    public BigDecimal calculateTotalCost(int reportId) {
        BigDecimal total = BigDecimal.ZERO;
        for (Damage d: findDamagesByReportId(reportId)) {
            total = total.add(d.getRepairCost());
        }
        return total;
    }

    public void finishReport(int reportId) {
        damageRepo.finishReport(reportId);
    }

    public void deleteDamage(int damageId) {
        damageRepo.deleteDamage(damageId);
    }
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

    public boolean hasDamages(int reportId) {
        return !damageRepo.findDamagesByReportId(reportId).isEmpty();
    }
}
