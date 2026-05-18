package edu.icet.repository;

import edu.icet.model.entity.DriverProfile;
import edu.icet.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DriverProfileRepository extends JpaRepository<DriverProfile, String> {
    Optional<DriverProfile> findByUser(User user);
    List<DriverProfile> findByStatusAndTransmissionAndRatingGreaterThanEqual(String status, String transmission, Double rating);
    List<DriverProfile> findByStatusAndTransmissionAndRatingLessThan(String status, String transmission, Double rating);
}
