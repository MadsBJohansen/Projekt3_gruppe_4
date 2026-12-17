package com.gruppe4.projekt3_gruppe_4.repository;

import com.gruppe4.projekt3_gruppe_4.model.Car;
import com.gruppe4.projekt3_gruppe_4.model.CarStatusChange;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public class CarRepo {

    private final JdbcTemplate jdbcTemplate;
    private final RowMapper<Car> carRowMapper = ((rs, rowNum) ->
            new Car(rs.getInt("id"),
                    rs.getString("vin"),
                    rs.getString("trim_level"),
                    rs.getInt("mileage"),
                    rs.getBigDecimal("base_price"),
                    rs.getBigDecimal("co2_emission"),
                    rs.getString("license_plate"),
                    rs.getInt("current_location_id"),
                    rs.getString("brand"),
                    rs.getString("model"),
                    rs.getInt("year")));

    private final RowMapper<CarStatusChange> statusChangeRowMapper = (rs, rowNum) ->
            new CarStatusChange(
                    rs.getObject("changed_at", LocalDateTime.class),
                    rs.getString("status")
            );

    // Ansvarlige: Mads Johansen, Aleni Agami
    public CarRepo(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // FOR UPDATE locks the car row until the transaction is done.
    // Used so two contracts cannot be made on the same car at the same time.
    // Ansvarlige: Aleni Agami, Mads Johansen
    public void lockCar(int carId) {
        String sql = "SELECT id FROM car WHERE id = ? FOR UPDATE";
        jdbcTemplate.queryForList(sql, Integer.class, carId);
    }

    // Ansvarlige: Mads Johansen, Rasmus Gøtze
    public Car findById(int id) {
        String sql = "SELECT * FROM car WHERE id = ?";
        try {
            return jdbcTemplate.queryForObject(sql, carRowMapper, id);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    // Ansvarlig: Aleni Agami
    public void updateMileage(int carId, int mileage) {
        String sql = "UPDATE car SET mileage = ? WHERE id = ?";
        jdbcTemplate.update(sql, mileage, carId);
    }

    // Ansvarlige: Mads Johansen, Aleni Agami
    public void update(Car car){
        String sql = """
                        UPDATE car
                        SET trim_level = ?,
                            mileage = ?,
                            base_price = ?,
                            co2_emission = ?,
                            license_plate = ?,
                            current_location_id = ?,
                            brand = ?,
                            model = ?,
                            year = ?
                        WHERE id = ?
                     """;
        jdbcTemplate.update(sql,
                car.getTrimLevel(),
                car.getMileage(),
                car.getBasePrice(),
                car.getCo2Emission(),
                car.getLicensePlate(),
                car.getCurrentLocationId(),
                car.getBrand(),
                car.getModel(),
                car.getYear(),
                car.getId());
    }

    // Ansvarlige: Mads Johansen, Aleni Agami
    public boolean existsByLicensePlate(String licensePlate) {
        String sql = "SELECT COUNT(*) FROM car WHERE license_plate = ?";

        Integer count = jdbcTemplate.queryForObject(
                sql, Integer.class, licensePlate
        );

        return count != null && count > 0;
    }

    // Ansvarlige: Mads Johansen, Aleni Agami
    public boolean existsByVin(String vin) {
        String sql = "SELECT COUNT(*) FROM car WHERE vin = ?";

        Integer count = jdbcTemplate.queryForObject(
                sql, Integer.class, vin
        );

        return count != null && count > 0;
    }

    // Ansvarlige: Mads Johansen, Aleni Agami, Gustav Clement
    public void saveCar(Car car) {
        String sql = """
                INSERT INTO car (
                    vin, trim_level, mileage, base_price, co2_emission,
                    license_plate, current_location_id, brand, model, year
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        jdbcTemplate.update(
                sql,
                car.getVin(),
                car.getTrimLevel(),
                car.getMileage(),
                car.getBasePrice(),
                car.getCo2Emission(),
                car.getLicensePlate(),
                car.getCurrentLocationId(),
                car.getBrand(),
                car.getModel(),
                car.getYear()
        );

        // The VIN is unique, so it is used to find the id the database gave the new car.
        Integer id = jdbcTemplate.queryForObject(
                "SELECT id FROM car WHERE vin = ?",
                Integer.class,
                car.getVin()
        );


        car.setId(id);
    }

    // Ansvarlige: Mads Johansen, Aleni Agami
    public void saveInitialStatus(int carId) {
        String sql = """
            INSERT INTO car_status_log (car_id, status)
            VALUES (?, ?)
            """;

        jdbcTemplate.update(sql, carId, "AVAILABLE");
    }

    // A status change is saved as a new row, so the old statuses are kept as history.
    // Ansvarlig: Rasmus Gøtze
    public void saveStatus(int carId, String status) {
        String sql = """
                INSERT INTO car_status_log (car_id, status)
                VALUES (?, ?)
                """;
        jdbcTemplate.update(sql, carId, status);
    }

    // The status is not saved in the car table.
    // The subquery finds the newest row in car_status_log for each car.
    // Ansvarlige: Gustav Clement, Aleni Agami, Rasmus Gøtze
    public List<Car> findAllCars() {
        String sql = """
                SELECT car.*,
                    (
                        SELECT status
                        FROM car_status_log
                        WHERE car_id = car.id
                        ORDER BY changed_at DESC, id DESC
                        LIMIT 1     
                    ) AS status
                FROM car
                ORDER BY car.id DESC
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Car car = carRowMapper.mapRow(rs, rowNum);
            car.setStatus(rs.getString("status"));
            return car;
        });
    }

    // Only finds cars where the newest status is the chosen status.
    // Without the subquery a car would also be found if it had the status earlier.
    // Ansvarlige: Gustav Clement, Mads Johansen, Aleni Agami, Rasmus Gøtze
    public List<Car> findCarsByStatus(String status) {
        String sql = """
                SELECT car.*
                FROM car
                JOIN car_status_log AS current_status ON current_status.car_id = car.id
                WHERE current_status.status = ?
                  AND current_status.id = (
                      SELECT status_history.id
                      FROM car_status_log AS status_history
                      WHERE status_history.car_id = car.id
                      ORDER BY status_history.changed_at DESC, status_history.id DESC
                      LIMIT 1
                  )
                """;

        List<Car> cars = jdbcTemplate.query(sql, carRowMapper, status);
        for (Car car : cars) {
            car.setStatus(status);
        }
        return cars;
    }

    // Ansvarlig: Aleni Agami
    public List<CarStatusChange> findStatusHistory(int carId) {
        String sql = """
                SELECT changed_at, status
                FROM car_status_log
                WHERE car_id = ?
                ORDER BY changed_at, id
                """;

        return jdbcTemplate.query(sql, statusChangeRowMapper, carId);
    }

    // The newest status row. If two rows have the same time, the newest id wins.
    // Ansvarlig: Rasmus Gøtze
    public String findCurrentStatus(int carId) {
        String sql = """
            SELECT status FROM car_status_log
            WHERE car_id = ?
            ORDER BY changed_at DESC, id DESC
            LIMIT 1
            """;
        try {
            return jdbcTemplate.queryForObject(sql, String.class, carId);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    // Same as findCarsByStatus, but only counts the cars.
    // Ansvarlige: Gustav Clement, Aleni Agami, Mads Johansen
    public int countCarsByStatus(String status) {
        String sql = """
                SELECT COUNT(*)
                FROM car
                JOIN car_status_log AS current_status ON current_status.car_id = car.id
                WHERE current_status.status = ?
                  AND current_status.id = (
                      SELECT status_history.id
                      FROM car_status_log AS status_history
                      WHERE status_history.car_id = car.id
                      ORDER BY status_history.changed_at DESC, status_history.id DESC
                      LIMIT 1)
                """;

        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, status);

        if (count != null) {
            return count;
        } else {
            return 0;
        }
    }

}