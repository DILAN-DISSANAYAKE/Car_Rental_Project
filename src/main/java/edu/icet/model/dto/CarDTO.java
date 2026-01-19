package edu.icet.model.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class CarDTO {
    private String carId;
    private String brand;
    private Integer seatingCapacity;
    private String model;
    private String fuelType;
    private Double pricePerDay;
    private String status;
}