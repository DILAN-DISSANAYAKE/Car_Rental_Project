package edu.icet.service;

import edu.icet.model.dto.CarDTO;
import edu.icet.model.entity.Car;
import edu.icet.repository.CarRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CarService {

    private final CarRepository carRepository;
    private final ModelMapper modelMapper;

    public List<CarDTO> getAllCars() {
        return carRepository.findAll().stream()
                .map(car -> modelMapper.map(car, CarDTO.class))
                .collect(Collectors.toList());
    }

    public List<CarDTO> getCarsByStatus(String status) {
        return carRepository.findByStatus(status).stream()
                .map(car -> modelMapper.map(car, CarDTO.class))
                .collect(Collectors.toList());
    }

    public CarDTO addCar(CarDTO carDTO) {
        Car car = modelMapper.map(carDTO, Car.class);
        
        // Generate Sequential ID
        String lastId = carRepository.findTopByOrderByCarIdDesc()
                .map(Car::getCarId)
                .orElse("C000");
        
        try {
            int idNum = Integer.parseInt(lastId.substring(1));
            car.setCarId(String.format("C%03d", idNum + 1));
        } catch (Exception e) {
            car.setCarId("C001");
        }

        car = carRepository.save(car);
        return modelMapper.map(car, CarDTO.class);
    }

    public CarDTO updateCar(String id, CarDTO carDTO) {
        Car existingCar = carRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Car not found with id: " + id));
        
        existingCar.setBrand(carDTO.getBrand());
        existingCar.setModel(carDTO.getModel());
        existingCar.setSeatingCapacity(carDTO.getSeatingCapacity());
        existingCar.setFuelType(carDTO.getFuelType());
        existingCar.setPricePerDay(carDTO.getPricePerDay());
        existingCar.setStatus(carDTO.getStatus());
        existingCar.setImageUrl(carDTO.getImageUrl());
        
        existingCar = carRepository.save(existingCar);
        return modelMapper.map(existingCar, CarDTO.class);
    }

    public void deleteCar(String id) {
        Car existingCar = carRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Car not found with id: " + id));
        existingCar.setStatus("NOT_AVAILABLE");
        carRepository.save(existingCar);
    }
}
