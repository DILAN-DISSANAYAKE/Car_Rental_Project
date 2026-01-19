package edu.icet.model.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Entity
public class Payment {
    @Id
    private String paymentId;
    @OneToOne
    @JoinColumn(name = "booking_id")
    private Booking booking;
    private String paymentMethod;
    private String paymentDate;
    private Double amount;
}
