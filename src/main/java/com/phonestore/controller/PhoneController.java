package com.phonestore.controller;

import com.phonestore.entity.Phone;
import com.phonestore.service.PhoneService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/products")
@AllArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
public class PhoneController {

    private final PhoneService phoneService;

    @GetMapping
    public ResponseEntity<List<Phone>> getAllPhones() {
        return ResponseEntity.ok(phoneService.getActivePhones());
    }

    @GetMapping("/available")
    public ResponseEntity<List<Phone>> getAvailablePhones() {
        return ResponseEntity.ok(phoneService.getAvailablePhones());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Phone> getPhoneById(@PathVariable Long id) {
        Optional<Phone> phone = phoneService.getPhoneById(id);
        return phone.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/search")
    public ResponseEntity<List<Phone>> searchPhones(@RequestParam String name) {
        return ResponseEntity.ok(phoneService.searchPhonesByName(name));
    }

    @GetMapping("/brand/{brand}")
    public ResponseEntity<List<Phone>> getPhonesByBrand(@PathVariable String brand) {
        return ResponseEntity.ok(phoneService.getPhonesByBrand(brand));
    }

    @PostMapping
    public ResponseEntity<Phone> createPhone(@RequestBody Phone phone) {
        return ResponseEntity.status(HttpStatus.CREATED).body(phoneService.savePhone(phone));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Phone> updatePhone(@PathVariable Long id, @RequestBody Phone phone) {
        Phone updatedPhone = phoneService.updatePhone(id, phone);
        if (updatedPhone != null) {
            return ResponseEntity.ok(updatedPhone);
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePhone(@PathVariable Long id) {
        phoneService.deletePhone(id);
        return ResponseEntity.noContent().build();
    }
}
