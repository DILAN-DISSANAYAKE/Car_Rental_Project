package edu.icet.model.entity;

import edu.icet.model.enums.Role;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Entity
public class User {
    @Id
    private String userId;
    
    @Column(unique = true)
    private String email;
    
    private String name;
    
    private String profilePictureUrl;
    
    @Enumerated(EnumType.STRING)
    private Role role;
    
    private Boolean isBanned = false;
}