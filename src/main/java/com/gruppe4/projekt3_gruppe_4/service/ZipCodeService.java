package com.gruppe4.projekt3_gruppe_4.service;

import com.gruppe4.projekt3_gruppe_4.model.ZipCode;
import com.gruppe4.projekt3_gruppe_4.repository.ZipCodeRepo;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ZipCodeService {
    private final ZipCodeRepo zipCodeRepo;

    // Ansvarlig: Mads Johansen
    public ZipCodeService(ZipCodeRepo zipCodeRepo) {
        this.zipCodeRepo = zipCodeRepo;
    }

    // Ansvarlig: Mads Johansen
    public ZipCode findByZipCode(String zipCode){
        return zipCodeRepo.findByZipCode(zipCode);
    }

    // Ansvarlig: Mads Johansen
    public ZipCode findById(int id){
        return zipCodeRepo.findById(id);
    }

    // Ansvarlig: Mads Johansen
    public List<ZipCode> findAllZipCodes(){
        return zipCodeRepo.findAllZipCodes();
    }
}
