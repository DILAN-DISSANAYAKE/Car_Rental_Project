package edu.icet.repository;

import edu.icet.model.entity.Car;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CarRepository extends JpaRepository<Car, String> {
    Optional<Car> findTopByOrderByCarIdDesc();
    List<Car> findByStatus(String status);
}
