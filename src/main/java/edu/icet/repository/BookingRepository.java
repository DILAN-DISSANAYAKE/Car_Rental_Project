package edu.icet.repository;

import edu.icet.model.entity.Booking;
import edu.icet.model.entity.Car;
import edu.icet.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, String> {
    List<Booking> findByUserAndCarAndBookingStatusIn(User user, Car car, List<String> statuses);
    List<Booking> findByCarAndBookingStatusIn(Car car, List<String> statuses);
    List<Booking> findByCustomerOrderByStartDateDesc(User customer);
    List<Booking> findByDriverOrderByStartDateDesc(User driver);
    List<Booking> findAllByOrderByStartDateDesc();

    // Check for overlapping dates for a specific car
    @Query("SELECT b FROM Booking b WHERE b.car = :car AND b.bookingStatus IN :statuses AND b.startDate <= :endDate AND b.endDate >= :startDate")
    List<Booking> findOverlappingBookingsForCar(@Param("car") Car car, @Param("statuses") List<String> statuses, @Param("startDate") String startDate, @Param("endDate") String endDate);

    // Check for overlapping dates for a specific driver
    @Query("SELECT b FROM Booking b WHERE b.driver = :driver AND b.bookingStatus IN :statuses AND b.startDate <= :endDate AND b.endDate >= :startDate")
    List<Booking> findOverlappingBookingsForDriver(@Param("driver") User driver, @Param("statuses") List<String> statuses, @Param("startDate") String startDate, @Param("endDate") String endDate);
}
