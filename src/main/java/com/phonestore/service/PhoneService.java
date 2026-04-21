package com.phonestore.service;

import com.phonestore.entity.Phone;
import com.phonestore.repository.PhoneRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@AllArgsConstructor
public class PhoneService {

    private final PhoneRepository phoneRepository;

    public List<Phone> getAllPhones() {
        return phoneRepository.findAll();
    }

    public List<Phone> getActivePhones() {
        return phoneRepository.findByActiveTrue();
    }

    public List<Phone> getAvailablePhones() {
        return phoneRepository.findAvailablePhones();
    }

    public Optional<Phone> getPhoneById(Long id) {
        return phoneRepository.findById(id);
    }

    public Phone savePhone(Phone phone) {
        return phoneRepository.save(phone);
    }

    public Phone updatePhone(Long id, Phone phone) {
        Optional<Phone> existingPhone = phoneRepository.findById(id);
        if (existingPhone.isPresent()) {
            Phone phoneToUpdate = existingPhone.get();
            phoneToUpdate.setName(phone.getName());
            phoneToUpdate.setDescription(phone.getDescription());
            phoneToUpdate.setPrice(phone.getPrice());
            phoneToUpdate.setQuantity(phone.getQuantity());
            phoneToUpdate.setBrand(phone.getBrand());
            phoneToUpdate.setModel(phone.getModel());
            phoneToUpdate.setColor(phone.getColor());
            phoneToUpdate.setStorage(phone.getStorage());
            phoneToUpdate.setRam(phone.getRam());
            phoneToUpdate.setImageUrl(phone.getImageUrl());
            phoneToUpdate.setActive(phone.getActive());
            phoneToUpdate.setDiscountPercent(phone.getDiscountPercent());
            return phoneRepository.save(phoneToUpdate);
        }
        return null;
    }

    public void deletePhone(Long id) {
        phoneRepository.deleteById(id);
    }

    public List<Phone> searchPhonesByName(String name) {
        return phoneRepository.findByNameContainingIgnoreCase(name);
    }

    public List<Phone> getPhonesByBrand(String brand) {
        return phoneRepository.findPhonesByBrandOrderByPrice(brand);
    }
}
