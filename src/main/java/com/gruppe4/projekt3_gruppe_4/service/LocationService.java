package com.gruppe4.projekt3_gruppe_4.service;

import com.gruppe4.projekt3_gruppe_4.exceptions.LocationException;
import com.gruppe4.projekt3_gruppe_4.model.Location;
import com.gruppe4.projekt3_gruppe_4.repository.LocationRepo;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LocationService {

    private final LocationRepo locationRepo;

    public LocationService(LocationRepo locationRepo) {
        this.locationRepo = locationRepo;
    }

    public List<Location> findAllLocations() {
        return locationRepo.findAllLocations();
    }

    public Location findById(int id){
        return locationRepo.findById(id);
    }

    public void createLocation(Location location) {
        if (location.getZipCodeId() < 1) {
            throw new LocationException("A zipcode must be chosen");
        }
        if (location.getName().isBlank()) {
            throw new LocationException("A name must be written");
        }
        if (location.getStreetAddress().isBlank()) {
            throw new LocationException("A streetname must be written");
        }
        try {
            locationRepo.createLocation(location);
        } catch (DataIntegrityViolationException e) {
            throw new LocationException("Check the location details and zip code.", e);
        }
    }
}