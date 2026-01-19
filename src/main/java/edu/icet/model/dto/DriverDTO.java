package edu.icet.model.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class DriverDTO {
    private String driverId;
    private String name;
    private String licenseNo;
    private String status;
}
