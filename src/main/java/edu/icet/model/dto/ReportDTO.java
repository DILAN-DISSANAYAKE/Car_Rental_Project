package edu.icet.model.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class ReportDTO {
    private Double monthlyRevenue;
    private String mostBookedCar;
    private String topRatedDriver;
}
