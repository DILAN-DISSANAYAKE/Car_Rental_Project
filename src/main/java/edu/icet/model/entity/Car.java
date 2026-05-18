package edu.icet.model.entity;

import edu.icet.model.enums.FuelType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
    @Enumerated(EnumType.STRING)
    private FuelType fuelType;
    private Double pricePerDay;
    private String status;
    private String imageUrl;
    private String transmission;
    private Integer quantity;
}
