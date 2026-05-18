package edu.icet.model.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.JoinColumn;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Entity
public class DriverProfile {
    @Id
    private String id;
    
    @OneToOne
    @JoinColumn(name = "user_id")
    private User user;
    
    private String licenseNo;
    private Double rating;
    private String transmission;
    private String status;
}