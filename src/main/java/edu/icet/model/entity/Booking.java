package edu.icet.model.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Booking {
    @Id
    private String bookingId;
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
    @ManyToOne
    @JoinColumn(name = "car_id")
    private Car car;
    @ManyToOne
    @JoinColumn(name = "customer_id")
    private User customer;
    @ManyToOne
    @JoinColumn(name = "driver_id")
    private User driver;
    private String startDate;
    private String endDate;
    private Double totalPrice;
    private Double amountPaid;
    private Double balanceDue;
    private Boolean withDriver;
    private Boolean premiumDriver;
    private String bookingStatus;
}