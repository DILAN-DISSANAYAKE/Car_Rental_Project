package edu.icet.model.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class PaymentDTO {
    private String paymentId;
    private BookingDTO bookingDTO;
    private String paymentMethod;
    private String paymentDate;
    private Double amount;
}
