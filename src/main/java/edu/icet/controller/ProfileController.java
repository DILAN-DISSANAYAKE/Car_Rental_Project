package edu.icet.controller;

import edu.icet.model.entity.CustomerProfile;
import edu.icet.service.ProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profiles")
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;

    @PutMapping("/{userId}")
    public CustomerProfile updateProfile(@PathVariable String userId, @RequestBody CustomerProfile profile) {
        return profileService.updateProfile(userId, profile);
    }

    @PostMapping("/{userId}/verify")
    public CustomerProfile verifyProfile(@PathVariable String userId) {
        return profileService.verifyProfile(userId);
    }

    @GetMapping("/{userId}")
    public CustomerProfile getProfile(@PathVariable String userId) {
        return profileService.getProfile(userId);
    }
}