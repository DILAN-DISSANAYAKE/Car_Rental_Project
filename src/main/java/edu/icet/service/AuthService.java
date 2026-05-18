package edu.icet.service;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import edu.icet.model.entity.CustomerProfile;
import edu.icet.model.enums.Role;
import edu.icet.model.entity.User;
import edu.icet.repository.CustomerProfileRepository;
import edu.icet.repository.UserRepository;
import edu.icet.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final CustomerProfileRepository customerProfileRepository;
    private final JwtUtil jwtUtil;

    private static final String CLIENT_ID = "615349117784-icf2umpmfbjpuu9phrt1j9u4754g0sg7.apps.googleusercontent.com";

    public Map<String, Object> processGoogleLogin(String idTokenString) {
        String email = "";
        String name = "";
        String pictureUrl = "";

        try {
            GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(new NetHttpTransport(), new GsonFactory())
                    .setAudience(Collections.singletonList(CLIENT_ID))
                    .build();

            GoogleIdToken idToken = verifier.verify(idTokenString);
            
            if (idToken != null) {
                GoogleIdToken.Payload payload = idToken.getPayload();
                email = payload.getEmail();
                name = (String) payload.get("name");
                pictureUrl = (String) payload.get("picture");
            } else {
                throw new RuntimeException("Invalid ID token. Verification failed.");
            }
            
        } catch (Exception e) {
            throw new RuntimeException("Error processing real Google login token: " + e.getMessage(), e);
        }

        Optional<User> optionalUser = userRepository.findByEmail(email);
        User user;
        if (optionalUser.isEmpty()) {
            user = new User();
            user.setUserId(UUID.randomUUID().toString());
            user.setEmail(email);
            user.setName(name);
            user.setProfilePictureUrl(pictureUrl);
            
            if (email.contains("admin")) {
                user.setRole(Role.ADMIN);
            } else if (email.contains("driver")) {
                user.setRole(Role.DRIVER);
            } else {
                user.setRole(Role.CUSTOMER);
            }
            
            user = userRepository.save(user);

            CustomerProfile profile = new CustomerProfile();
            profile.setId(UUID.randomUUID().toString());
            profile.setUser(user);
            customerProfileRepository.save(profile);
        } else {
            user = optionalUser.get();
            if (Boolean.TRUE.equals(user.getIsBanned())) {
                throw new RuntimeException("Your account has been banned. Please contact the administrator.");
            }
        }

        String jwt = jwtUtil.generateToken(user);

        Map<String, Object> userResponse = new HashMap<>();
        userResponse.put("userId", user.getUserId());
        userResponse.put("name", user.getName());
        userResponse.put("email", user.getEmail());
        userResponse.put("role", user.getRole().name());
        userResponse.put("profilePictureUrl", user.getProfilePictureUrl());

        Map<String, Object> response = new HashMap<>();
        response.put("token", jwt);
        response.put("user", userResponse);
        return response;
    }
}
