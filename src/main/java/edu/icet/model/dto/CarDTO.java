package edu.icet.model.dto;

import edu.icet.model.enums.FuelType;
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
    private FuelType fuelType;
    private Double pricePerDay;
    private String status;
    private String imageUrl;
    private String transmission;
    private Integer quantity;
}
