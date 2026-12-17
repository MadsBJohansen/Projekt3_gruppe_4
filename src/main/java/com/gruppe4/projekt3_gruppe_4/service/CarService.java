package com.gruppe4.projekt3_gruppe_4.service;

import com.gruppe4.projekt3_gruppe_4.enums.CarStatus;
import com.gruppe4.projekt3_gruppe_4.exceptions.CarException;
import com.gruppe4.projekt3_gruppe_4.model.Car;
import com.gruppe4.projekt3_gruppe_4.model.CarStatusChange;
import com.gruppe4.projekt3_gruppe_4.repository.CarRepo;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Year;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class CarService {

    private final CarRepo carRepo;

    // Ansvarlig: Aleni Agami
    public CarService(CarRepo carRepo) {
        this.carRepo = carRepo;
    }

    // Ansvarlig: Aleni Agami
    public List<Car> findAllCars() {
        return carRepo.findAllCars();
    }

    // Ansvarlige: Mads Johansen, Aleni Agami, Gustav Clement
    public void updateCar(Car car) {
        validateMaxCarYear(car);
        try {
            carRepo.update(car);
        } catch (DuplicateKeyException exception) {
            throw new CarException("A car with this license plate is already registered.", exception);
        } catch (DataIntegrityViolationException exception) {
            throw new CarException("Check the car details and location.", exception);
        }
    }

    // Ansvarlig: Aleni Agami
    public void updateMileage(int carId, int mileage) {
        carRepo.updateMileage(carId, mileage);
    }

    // Ansvarlig: Rasmus Gøtze
    public void changeStatus(int carId, CarStatus status) {
        carRepo.saveStatus(carId, status.name());
    }

    // Ansvarlig: Aleni Agami
    public void lockCar(int carId) {
        carRepo.lockCar(carId);
    }

    // Ansvarlige: Mads Johansen, Rasmus Gøtze, Aleni Agami
    public Car findById(int id) {
        Car car = carRepo.findById(id);
        if (car == null) throw new CarException("Car not found");
        return car;
    }

    // Ansvarlig: Aleni Agami
    public List<CarStatusChange> findStatusHistory(int carId) {
        return carRepo.findStatusHistory(carId);
    }

    // Ansvarlig: Rasmus Gøtze
    public String getCurrentStatus(int carId) {
        return carRepo.findCurrentStatus(carId);
    }


    // The car is not deleted from the database, it only gets the status DISCHARGED.
    // That way the car's contracts and status history are kept.
    // Ansvarlig: Aleni Agami
    public void removeCar(int carId) {
        if (CarStatus.RENTED.name().equals(getCurrentStatus(carId))) {
            throw new CarException("This car is currently rented.");
        }

        changeStatus(carId, CarStatus.DISCHARGED);
    }

    // Ansvarlig: Aleni Agami
    @Transactional
    public void createCar(Car car) {
        validateRequiredFields(car);
        validateCarDetails(car);
        validateMaxCarYear(car);
        checkDuplicates(car);

        // The car and its first status (AVAILABLE) are saved together or not at all.
        try {
            carRepo.saveCar(car);
            carRepo.saveInitialStatus(car.getId());
        } catch (DuplicateKeyException e) {
            throw new CarException("A car with this VIN or license plate is already registered.", e);
        } catch (DataIntegrityViolationException e) {
            throw new CarException("Check the car details and location.", e);
        }
    }

    // Ansvarlig: Aleni Agami
    private void validateRequiredFields(Car car) {
        if (car == null) {
            throw new CarException("Car information is required.");
        }

        if (isMissing(car.getVin())) {
            throw new CarException("VIN is required.");
        }

        if (isMissing(car.getLicensePlate())) {
            throw new CarException("License plate is required.");
        }

        if (isMissing(car.getBrand())) {
            throw new CarException("Brand is required.");
        }

        if (isMissing(car.getModel())) {
            throw new CarException("Model is required.");
        }

        if (isMissing(car.getTrimLevel())) {
            throw new CarException("Trim level is required.");
        }

        if (car.getCurrentLocationId() <= 0) {
            throw new CarException("A location must be selected.");
        }
    }

    // Ansvarlig: Aleni Agami
    private void validateCarDetails(Car car) {
        if (car.getVin().length() != 17) {
            throw new CarException(
                    "VIN must contain exactly 17 characters."
            );
        }

        // 2 capital letters followed by 5 digits, fx AB12345.
        if (!car.getLicensePlate().matches("[A-Z]{2}[0-9]{5}")) {
            throw new CarException("License plate must contain 2 letters and 5 digits."
            );
        }

        if (car.getYear() < Year.now().getValue() - 5) {
            throw new CarException("The car must not be more than 5 years old.");
        }

        if (car.getMileage() < 0) {
            throw new CarException("Mileage must not be negative.");
        }

        if (car.getBasePrice() == null
                || car.getBasePrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new CarException("Base price must be greater than zero.");
        }

        if (car.getCo2Emission() == null
                || car.getCo2Emission().compareTo(BigDecimal.ZERO) < 0) {
            throw new CarException("CO2 emission must not be negative.");
        }
    }

    // Next year's models can already be bought, so the max year is this year + 1.
    // Ansvarlig: Aleni Agami
    public int getMaxCarYear() {
        return Year.now().getValue() + 1;
    }

    // Ansvarlig: Aleni Agami
    private void validateMaxCarYear(Car car) {
        int maxCarYear = getMaxCarYear();
        if (car.getYear() > maxCarYear) {
            throw new CarException("Car year cannot be later than " + maxCarYear + ".");
        }
    }

    // Ansvarlige: Aleni Agami, Gustav Clement
    private void checkDuplicates(Car car) {
        if (carRepo.existsByVin(car.getVin())) {
            throw new CarException(
                    "A car with this VIN is already registered."
            );
        }

        if (carRepo.existsByLicensePlate(car.getLicensePlate())) {
            throw new CarException("A car with this license plate is already registered.");
        }
    }

    // Ansvarlig: Aleni Agami
    private boolean isMissing(String value) {
        return value == null || value.isBlank();
    }

    // Ansvarlige: Mads Johansen, Aleni Agami
    public List<Car> findAllCarsOrderedByStatus() {
        List<Car> carsByStatus = new ArrayList<>(findAllCars());
        carsByStatus.sort(Comparator.comparingInt(this::carStatusOrder));
        return carsByStatus;
    }

    // Sorts the cars in the same order as the statuses in the CarStatus enum.
    // Ansvarlige: Mads Johansen, Aleni Agami
    private int carStatusOrder(Car car) {
        for (CarStatus status : CarStatus.values()) {
            if (status.name().equals(car.getStatus())) {
                return status.ordinal();
            }
        }
        // Older database rows can still contain a retired status.
        return Integer.MAX_VALUE;
    }

    // Ansvarlig: Gustav Clement
    public boolean canRemove(int carId) {
        String status = getCurrentStatus(carId);
        return !CarStatus.DISCHARGED.name().equals(status)
                && !CarStatus.RENTED.name().equals(status);
    }

    // Ansvarlig: Aleni Agami
    @Transactional
    public void markAsAvailable(int carId) {
        // Locks the car, so a new contract cannot be made on it at the same time.
        lockCar(carId);
        if (!canMarkAsAvailable(carId)) {
            throw new CarException("This car cannot be marked as available.");
        }
        changeStatus(carId, CarStatus.AVAILABLE);
    }

    // Only a returned car or a car under repair can be marked as available.
    // Ansvarlige: Gustav Clement, Aleni Agami
    public boolean canMarkAsAvailable(int carId) {
        String status = getCurrentStatus(carId);
        return CarStatus.RETURNED.name().equals(status)
                || CarStatus.UNDER_REPAIR.name().equals(status);
    }

    // Ansvarlig: Gustav Clement
    public List<Car> findCarsByStatus(String status) {
        return carRepo.findCarsByStatus(status);
    }
}

