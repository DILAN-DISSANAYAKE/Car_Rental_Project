package edu.icet.controller;

import edu.icet.model.dto.CarDTO;
import edu.icet.model.enums.FuelType;
import edu.icet.service.CarService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cars")
@RequiredArgsConstructor
public class CarController {

    private final CarService carService;

    @GetMapping
    public List<CarDTO> getAllCars() {
        return carService.getAllCars();
    }

    @GetMapping("/status/{status}")
    public List<CarDTO> getCarsByStatus(@PathVariable String status) {
        return carService.getCarsByStatus(status);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public CarDTO addCar(@RequestBody CarDTO carDTO) {
        return carService.addCar(carDTO);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public CarDTO updateCar(@PathVariable String id, @RequestBody CarDTO carDTO) {
        return carService.updateCar(id, carDTO);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public void deleteCar(@PathVariable String id) {
        carService.deleteCar(id);
    }

    @GetMapping("/fuel-types")
    public FuelType[] getFuelTypes() {
        return FuelType.values();
    }
}
