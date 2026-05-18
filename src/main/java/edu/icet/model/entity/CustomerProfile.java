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
public class CustomerProfile {
    @Id
    private String id;
    
    @OneToOne
    @JoinColumn(name = "user_id")
    private User user;
    
    private String nic;
    private String contactNo;
    private String address;
    private String drivingLicenseNo;
    private Boolean isVerified = false;
}