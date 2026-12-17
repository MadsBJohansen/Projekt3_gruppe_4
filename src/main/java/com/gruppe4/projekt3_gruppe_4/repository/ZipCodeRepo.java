package com.gruppe4.projekt3_gruppe_4.repository;

import com.gruppe4.projekt3_gruppe_4.model.ZipCode;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ZipCodeRepo {
    private final JdbcTemplate jdbcTemplate;
    private final RowMapper<ZipCode> zipCodeRowMapper = (rs, rowNum) -> (new ZipCode(
            rs.getInt("id"),
            rs.getString("zip_code"),
            rs.getString("city")
    ));

    // Ansvarlig: MJ
    public ZipCodeRepo(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Ansvarlige: MJ, AA
    public List<ZipCode> findAllZipCodes(){
        String sql = "SELECT * FROM zip_code ORDER BY zip_code ASC";
        return jdbcTemplate.query(sql, zipCodeRowMapper);
    }

    // Ansvarlig: MJ
    public ZipCode findById(int id){
        String sql = "SELECT * FROM zip_code WHERE id = ?";
        return  jdbcTemplate.queryForObject(sql, zipCodeRowMapper, id);
    }

    // Ansvarlig: MJ
    public ZipCode findByZipCode(String zipCode){
        String sql = "SELECT * FROM zip_code WHERE zip_code = ?";
        try {
           return jdbcTemplate.queryForObject(sql, zipCodeRowMapper, zipCode);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }
}
