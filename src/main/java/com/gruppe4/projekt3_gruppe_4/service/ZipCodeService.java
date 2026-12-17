package com.gruppe4.projekt3_gruppe_4.service;

import com.gruppe4.projekt3_gruppe_4.model.ZipCode;
import com.gruppe4.projekt3_gruppe_4.repository.ZipCodeRepo;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ZipCodeService {
    private final ZipCodeRepo zipCodeRepo;

    // Ansvarlig: MJ
    public ZipCodeService(ZipCodeRepo zipCodeRepo) {
        this.zipCodeRepo = zipCodeRepo;
    }

    // Ansvarlig: MJ
    public ZipCode findByZipCode(String zipCode){
        return zipCodeRepo.findByZipCode(zipCode);
    }

    // Ansvarlig: MJ
    public ZipCode findById(int id){
        return zipCodeRepo.findById(id);
    }

    // Ansvarlig: MJ
    public List<ZipCode> findAllZipCodes(){
        return zipCodeRepo.findAllZipCodes();
    }
}
