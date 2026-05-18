package edu.icet.repository;

import edu.icet.model.entity.CustomerProfile;
import edu.icet.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CustomerProfileRepository extends JpaRepository<CustomerProfile, String> {
    Optional<CustomerProfile> findByUser(User user);
}