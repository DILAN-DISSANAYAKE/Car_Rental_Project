package edu.icet.service;

import edu.icet.model.entity.CustomerProfile;
import edu.icet.model.entity.User;
import edu.icet.repository.CustomerProfileRepository;
import edu.icet.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private final CustomerProfileRepository customerProfileRepository;
    private final UserRepository userRepository;

    public CustomerProfile updateProfile(String userId, CustomerProfile profileData) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        CustomerProfile profile = customerProfileRepository.findByUser(user)
                .orElse(new CustomerProfile());
        
        if (profile.getId() == null) {
            profile.setId(UUID.randomUUID().toString());
            profile.setUser(user);
        }
        
        if (profileData.getNic() != null && !profileData.getNic().isEmpty()) {
            profile.setNic(profileData.getNic());
        }
        if (profileData.getAddress() != null && !profileData.getAddress().isEmpty()) {
            profile.setAddress(profileData.getAddress());
        }
        if (profileData.getContactNo() != null && !profileData.getContactNo().isEmpty()) {
            profile.setContactNo(profileData.getContactNo());
        }
        if (profileData.getDrivingLicenseNo() != null && !profileData.getDrivingLicenseNo().isEmpty()) {
            profile.setDrivingLicenseNo(profileData.getDrivingLicenseNo());
        }
        
        return customerProfileRepository.save(profile);
    }

    public CustomerProfile verifyProfile(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        CustomerProfile profile = customerProfileRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Profile not found. Please complete it first."));
        
        if (profile.getNic() == null || profile.getNic().isEmpty()) {
            throw new RuntimeException("Verification failed: NIC is required.");
        }
        
        profile.setIsVerified(true);
        return customerProfileRepository.save(profile);
    }

    public CustomerProfile getProfile(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return customerProfileRepository.findByUser(user)
                .orElse(new CustomerProfile());
    }
}