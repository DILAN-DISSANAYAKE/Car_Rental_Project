package edu.icet.model.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Car {
    @Id
    private String carId;
    private String brand;
    private Integer seatingCapacity;
    private String model;
    private String fuelType;
    private Double pricePerDay;
    private String status;
}