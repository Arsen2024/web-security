package com.example.carmanagementsystem;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

@RestController
@RequestMapping("/cars")
public class CarController {
    private final CarRepository carRepository;

    public CarController(CarRepository carRepository){
        this.carRepository = carRepository;
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'SUPERUSER')")
    @PostMapping
    public ResponseEntity<Car> createCar(@RequestBody Car car) {
        Car savedCar = carRepository.save(car);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedCar);
    }

    @PreAuthorize("hasAnyRole('USER', 'ADMIN', 'SUPERUSER')")
    @GetMapping
    public List<Car> getAllCars() {
        return carRepository.findAll();
    }

    @PreAuthorize("hasAnyRole('USER', 'ADMIN', 'SUPERUSER')")
    @GetMapping("/{id}")
    public ResponseEntity<Car> getCarById(@PathVariable String id) {
        return carRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'SUPERUSER')")
    @PutMapping("/{id}")
    public ResponseEntity<Car> updateCar(
            @PathVariable String id,
            @RequestBody Car car
    ) {
        return carRepository.findById(id)
                .map(existingCar -> {
                    existingCar.setBrand(car.getBrand());
                    existingCar.setModel(car.getModel());
                    existingCar.setYear(car.getYear());

                    Car updatedCar = carRepository.save(existingCar);
                    return ResponseEntity.ok(updatedCar);
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PreAuthorize("hasRole('SUPERUSER')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCar(@PathVariable String id) {
        if (!carRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        carRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
