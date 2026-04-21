package com.phonestore.repository;

import com.phonestore.entity.Phone;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PhoneRepository extends JpaRepository<Phone, Long> {

    List<Phone> findByActiveTrue();

    List<Phone> findByBrand(String brand);

    List<Phone> findByNameContainingIgnoreCase(String name);

    @Query("SELECT p FROM Phone p WHERE p.active = true AND p.quantity > 0")
    List<Phone> findAvailablePhones();

    @Query("SELECT p FROM Phone p WHERE p.active = true AND p.brand = :brand ORDER BY p.price ASC")
    List<Phone> findPhonesByBrandOrderByPrice(@Param("brand") String brand);
}
