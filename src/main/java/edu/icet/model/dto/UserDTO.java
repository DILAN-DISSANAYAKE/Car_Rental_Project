package edu.icet.model.dto;

import edu.icet.model.enums.Role;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class UserDTO {
    private String userId;
    private String name;
    private String email;
    private String profilePictureUrl;
    private Role role;
    private Boolean isBanned = false;
}