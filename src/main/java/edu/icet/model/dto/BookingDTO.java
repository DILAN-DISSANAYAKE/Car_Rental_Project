package edu.icet.model.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class BookingDTO {
    private String bookingId;
    private String userId;
    private String carId;
    private String customerId;
    private String driverId;
    private String startDate;
    private String endDate;
    private Double totalPrice;
    private Double amountPaid;
    private Double balanceDue;
    private Boolean withDriver;
    private Boolean premiumDriver;
    private String bookingStatus;

    private String carBrand;
    private String carModel;
    private String carImageUrl;
    private String carTransmission;
    private String driverName;
    private String driverContact;
    private Double driverRating;
    private String customerName;
    private String customerContact;
}
