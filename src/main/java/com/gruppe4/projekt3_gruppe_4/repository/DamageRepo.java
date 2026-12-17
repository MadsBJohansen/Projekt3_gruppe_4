package com.gruppe4.projekt3_gruppe_4.repository;

import com.gruppe4.projekt3_gruppe_4.model.Damage;
import com.gruppe4.projekt3_gruppe_4.model.DamageReport;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class DamageRepo {
    private final JdbcTemplate jdbcTemplate;
    private final RowMapper<Damage> damageRowMapper = ((rs, rowNum) ->
            new Damage(
                    rs.getInt("id"),
                    rs.getInt("damage_report_id"),
                    rs.getString("description"),
                    rs.getBigDecimal("repair_cost")));

    private final RowMapper<DamageReport> damageReportRowMapper = (rs, rowNum) ->
        new DamageReport(
                rs.getInt("id"),
                rs.getInt("contract_id"),
                rs.getInt("user_id"),
                rs.getDate("date").toLocalDate(),
                rs.getBoolean("finished"));

    // Ansvarlig: GC
    public DamageRepo(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Ansvarlig: GC
    public void saveDamage(Damage damage) {
        String sql = "INSERT INTO damage (damage_report_id, description, repair_cost) VALUES (?,?,?)";
        jdbcTemplate.update(sql,
                    damage.getDamageReportId(),
                    damage.getDescription(),
                    damage.getRepairCost());
    }

    // Ansvarlig: GC
    public int saveReport(DamageReport damageReport) {
        String sql = "INSERT INTO damage_report(contract_id, user_id, date) VALUES (?, ?, ?)";
        jdbcTemplate.update(sql,
                    damageReport.getContractId(),
                    damageReport.getUserId(),
                    damageReport.getReportDate());
        return jdbcTemplate.queryForObject("SELECT LAST_INSERT_ID()", Integer.class);
    }

    // Ansvarlig: GC
    public DamageReport findReportByContractId(int contractId) {
        String sql = "SELECT * FROM damage_report WHERE contract_id = ?";
        try {
            return jdbcTemplate.queryForObject(sql, damageReportRowMapper, contractId);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    // Ansvarlig: GC
    public DamageReport findReportByReportId(int reportId) {
        String sql = "SELECT * FROM damage_report WHERE id = ?";
        try {
            return jdbcTemplate.queryForObject(sql, damageReportRowMapper, reportId);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    // Ansvarlig: GC
    public List<Damage> findDamagesByReportId(int reportId) {
        String sql = "SELECT * FROM damage WHERE damage_report_id = ?";
        return jdbcTemplate.query(sql, damageRowMapper, reportId);
    }

    // Ansvarlig: GC
    public List<DamageReport> findAllReports() {
        String sql = "SELECT * FROM damage_report ORDER BY contract_id";
        return jdbcTemplate.query(sql, damageReportRowMapper);
    }

    // Ansvarlig: GC
    public void finishReport(int reportId) {
        String sql  = "UPDATE damage_report SET finished = TRUE WHERE id = ?";
        jdbcTemplate.update(sql, reportId);
    }

    // Ansvarlig: GC
    public void deleteDamage(int damageId) {
        String sql = "DELETE FROM damage WHERE id = ?";
        jdbcTemplate.update(sql, damageId);
    }
}
