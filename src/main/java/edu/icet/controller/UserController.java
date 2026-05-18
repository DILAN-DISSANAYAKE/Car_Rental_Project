package edu.icet.controller;

import edu.icet.model.dto.UserDTO;
import edu.icet.model.enums.Role;
import edu.icet.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/role/{role}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public List<UserDTO> getUsersByRole(@PathVariable Role role) {
        return userService.getUsersByRole(role);
    }

    @PatchMapping("/{id}/role")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public UserDTO updateUserRole(@PathVariable String id, @RequestParam Role role) {
        return userService.updateUserRole(id, role);
    }

    @PatchMapping("/{id}/ban")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public UserDTO banUser(@PathVariable String id) {
        return userService.banUser(id);
    }

    @PatchMapping("/{id}/unban")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public UserDTO unbanUser(@PathVariable String id) {
        return userService.unbanUser(id);
    }
}
