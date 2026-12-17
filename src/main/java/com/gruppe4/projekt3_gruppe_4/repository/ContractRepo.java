package com.gruppe4.projekt3_gruppe_4.repository;


import com.gruppe4.projekt3_gruppe_4.model.Car;
import com.gruppe4.projekt3_gruppe_4.model.Contract;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.List;

@Repository
public class ContractRepo {
    private final JdbcTemplate jdbcTemplate;

    // Ansvarlig: Rasmus Gøtze
    public ContractRepo(JdbcTemplate jdbcTemplate){
        this.jdbcTemplate = jdbcTemplate;
    }
    private final RowMapper<Contract> contractRowMapper = (rs, rowNum) ->
            new Contract (rs.getInt("id"),
                    rs.getInt("customer_id"),
                    rs.getInt("car_id"),
                    rs.getInt("location_id"),
                    rs.getInt("user_id"),
                    rs.getDate("start_date").toLocalDate(),
                    rs.getObject("car_return_date", LocalDate.class),
                    rs.getObject("return_mileage", Integer.class),
                    rs.getObject("canceled_at", LocalDateTime.class),
                    rs.getInt("period"),
                    rs.getBigDecimal("monthly_price"));

    // Ansvarlig: Rasmus Gøtze
    public void saveContract(Contract contract){
        String sql = "INSERT INTO contract (customer_id, car_id, location_id, user_id, start_date, period, monthly_price) VALUES (?, ?, ?, ?, ?, ?, ?)";
        jdbcTemplate.update(sql,
                contract.getCustomerId(),
                contract.getCarId(),
                contract.getLocationId(),
                contract.getUserId(),
                contract.getStartDate(),
                contract.getPeriod(),
                contract.getMonthlyPrice());

    }

    // Only updates the contract if it is still open and has the same car and start date as when it was loaded.
    // Returns the number of updated rows (0 = not updated).
    // Ansvarlig: Aleni Agami
    public int registerReturn(int contractId, LocalDate returnDate, int returnMileage,
                              int carId, LocalDate startDate) {
        String sql = """
            UPDATE contract
            SET car_return_date = ?, return_mileage = ?
            WHERE id = ?
              AND car_id = ?
              AND start_date = ?
              AND car_return_date IS NULL
              AND canceled_at IS NULL
            """;

        return jdbcTemplate.update(sql, returnDate, returnMileage, contractId,
                carId, startDate);
    }

    // Ansvarlige: Rasmus Gøtze, Mads Johansen
    public Contract findById(int id) {
        String sql = "SELECT * FROM contract WHERE id = ?";
        return jdbcTemplate.queryForObject(sql, contractRowMapper, id);
    }

    // FOR UPDATE locks the row until the transaction is done.
    // Other users who want to change the same contract must wait.
    // Ansvarlig: Aleni Agami
    public Contract findByIdForUpdate(int id) {
        String sql = "SELECT * FROM contract WHERE id = ? FOR UPDATE";
        return jdbcTemplate.queryForObject(sql, contractRowMapper, id);
    }

    // Newest start date first. If two contracts start the same day, the newest id wins.
    // Returns null if the car has no contracts.
    // Ansvarlig: Aleni Agami
    public Integer findLatestContractId(int carId) {
        String sql = """
                SELECT id
                FROM contract
                WHERE car_id = ?
                ORDER BY start_date DESC, id DESC
                LIMIT 1
                """;
        List<Integer> ids = jdbcTemplate.queryForList(sql, Integer.class, carId);
        if (ids.isEmpty()) {
            return null;
        }
        return ids.getFirst();
    }

    // Finds the open contract (not canceled and not returned) with the earliest start date.
    // Ansvarlig: Rasmus Gøtze
    public Integer findCurrentContractId(int carId) {
        String sql = """
            SELECT id
            FROM contract
            WHERE car_id = ?
              AND canceled_at IS NULL
              AND car_return_date IS NULL
            ORDER BY start_date ASC, id ASC
            LIMIT 1
            """;
        List<Integer> ids = jdbcTemplate.queryForList(sql, Integer.class, carId);
        if (ids.isEmpty()) {
            return null;
        }
        return ids.getFirst();
    }

    // Ansvarlig: Gustav Clement
    public List<Contract> findAllContracts() {
        String sql = "SELECT * FROM contract";
        return jdbcTemplate.query(sql, contractRowMapper);
    }

    // Ansvarlige: Mads Johansen, Aleni Agami
    public int cancelContract(int id, LocalDateTime canceledAt) {
        String sql = """
                UPDATE contract
                SET canceled_at = ?
                WHERE id = ? AND canceled_at IS NULL
                """;
        return jdbcTemplate.update(sql, canceledAt, id);
    }

    // Ansvarlige: Aleni Agami, Mads Johansen
    public boolean hasContractsForCustomer(int customerId) {
        String sql = """
                    SELECT EXISTS (
                    SELECT 1
                    FROM contract
                    WHERE customer_id = ?
                    )
                """;
        return Boolean.TRUE.equals(jdbcTemplate.queryForObject(sql, Boolean.class, customerId));
    }

    // Checks if the car has other open contracts than this one (id <> ?).
    // Ansvarlige: Mads Johansen, Aleni Agami
    public boolean hasOtherOpenContract(int carId, int contractId) {
        String sql = """
                SELECT EXISTS (
                    SELECT 1
                    FROM contract
                    WHERE car_id = ?
                      AND id <> ?
                      AND canceled_at IS NULL
                      AND car_return_date IS NULL
                    )
                """;
        return Boolean.TRUE.equals(jdbcTemplate.queryForObject(sql, Boolean.class, carId, contractId));
    }

    // Checks if the car has another open contract that starts before the limit date.
    // Ansvarlig: Rasmus Gøtze
    public boolean hasOtherContractStartingBefore(int carId, int contractId, LocalDate limit) {
        String sql = """
                SELECT EXISTS (
                    SELECT 1
                    FROM contract
                    WHERE car_id = ?
                      AND id <> ?
                      AND canceled_at IS NULL
                      AND car_return_date IS NULL
                      AND start_date < ?
                )
                """;
        return Boolean.TRUE.equals(jdbcTemplate.queryForObject(sql, Boolean.class, carId, contractId, limit));
    }

    // Two periods overlap if each one starts before the other one ends.
    // 1 month is added to both periods, so there is always at least 1 month between two contracts on the same car.
    // The contract being edited is ignored (id <> ?), so it does not overlap with itself.
    // Ansvarlig: Rasmus Gøtze
    public boolean hasOverlappingContract(int carId, int contractId,
                                          LocalDate newStart, LocalDate newEnd) {
        String sql = """
            SELECT EXISTS (
                SELECT 1
                FROM contract
                WHERE car_id = ?
                  AND id <> ?
                  AND canceled_at IS NULL
                  AND car_return_date IS NULL
                  AND start_date < DATE_ADD(?, INTERVAL 1 MONTH)
                  AND DATE_ADD(start_date, INTERVAL period + 1 MONTH) > ?
            )
            """;
        return Boolean.TRUE.equals(jdbcTemplate.queryForObject(
                sql, Boolean.class, carId, contractId, newEnd, newStart));
    }

    // Ansvarlige: Mads Johansen, Aleni Agami
    public void updateContract(Contract contract){
        String sql = """
                        UPDATE contract
                        SET car_id = ?,
                            location_id = ?,
                            start_date = ?,
                            period = ?,
                            monthly_price = ?
                        WHERE id = ?
                     """;

        jdbcTemplate.update(sql,
                contract.getCarId(),
                contract.getLocationId(),
                contract.getStartDate(),
                contract.getPeriod(),
                contract.getMonthlyPrice(),
                contract.getId());
    }

    // Ansvarlig: Mads Johansen
    public List<Contract> findAllCarContracts(int carId){
        String sql = "SELECT * FROM contract WHERE car_id = ?";
        return jdbcTemplate.query(sql, contractRowMapper, carId);
    }
}
