package edu.icet.service;

import edu.icet.model.dto.BookingDTO;
import edu.icet.model.entity.*;
import edu.icet.repository.*;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final CarRepository carRepository;
    private final UserRepository userRepository;
    private final DriverProfileRepository driverProfileRepository;
    private final CustomerProfileRepository customerProfileRepository;
    private final PaymentRepository paymentRepository;
    private final EmailService emailService;
    private final ModelMapper modelMapper;

    private BookingDTO convertToFullDTO(Booking booking) {
        BookingDTO dto = modelMapper.map(booking, BookingDTO.class);
        if (booking.getCar() != null) {
            dto.setCarId(booking.getCar().getCarId());
            dto.setCarBrand(booking.getCar().getBrand());
            dto.setCarModel(booking.getCar().getModel());
            dto.setCarImageUrl(booking.getCar().getImageUrl());
            dto.setCarTransmission(booking.getCar().getTransmission());
        }
        if (booking.getCustomer() != null) {
            dto.setCustomerId(booking.getCustomer().getUserId());
            dto.setCustomerName(booking.getCustomer().getName());
            customerProfileRepository.findByUser(booking.getCustomer()).ifPresent(cp -> {
                dto.setCustomerContact(cp.getContactNo());
            });
        }
        if (booking.getDriver() != null) {
            dto.setDriverId(booking.getDriver().getUserId());
            dto.setDriverName(booking.getDriver().getName());
            driverProfileRepository.findByUser(booking.getDriver()).ifPresent(dp -> {
                dto.setDriverRating(dp.getRating());
                dto.setDriverContact("Contact Driver via App"); 
            });
        }
        return dto;
    }

    public List<BookingDTO> getMyBookings(String customerId) {
        User customer = userRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
        return bookingRepository.findByCustomerOrderByStartDateDesc(customer).stream()
                .map(this::convertToFullDTO)
                .collect(Collectors.toList());
    }

    public List<BookingDTO> getDriverBookings(String driverId) {
        User driver = userRepository.findById(driverId)
                .orElseThrow(() -> new RuntimeException("Driver not found"));
        return bookingRepository.findByDriverOrderByStartDateDesc(driver).stream()
                .map(this::convertToFullDTO)
                .collect(Collectors.toList());
    }

    public List<BookingDTO> getAllBookings() {
        return bookingRepository.findAllByOrderByStartDateDesc().stream()
                .map(this::convertToFullDTO)
                .collect(Collectors.toList());
    }

    public BookingDTO createBooking(BookingDTO bookingDTO) {
        Car car = carRepository.findById(bookingDTO.getCarId())
                .orElseThrow(() -> new RuntimeException("Car not found"));
        User customerUser = userRepository.findById(bookingDTO.getCustomerId())
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        // 1. Prevent User from double booking the same car on overlapping dates
        List<Booking> activeBookings = bookingRepository.findByUserAndCarAndBookingStatusIn(
                customerUser, car, Arrays.asList("PENDING", "CONFIRMED"));
        
        for (Booking existing : activeBookings) {
            if (existing.getStartDate().compareTo(bookingDTO.getEndDate()) <= 0 && existing.getEndDate().compareTo(bookingDTO.getStartDate()) >= 0) {
                throw new RuntimeException("You already have an active booking for this car on overlapping dates.");
            }
        }

        // 2. Full Date-Range Availability Check for Car
        List<Booking> carOverlaps = bookingRepository.findOverlappingBookingsForCar(
                car, Arrays.asList("PENDING", "CONFIRMED"), bookingDTO.getStartDate(), bookingDTO.getEndDate());
        
        if (car.getQuantity() != null && (car.getQuantity() - carOverlaps.size() <= 0)) {
            throw new RuntimeException("This car is completely out of stock for the selected date range.");
        }
        
        CustomerProfile profile = customerProfileRepository.findByUser(customerUser)
                .orElseThrow(() -> new RuntimeException("User profile not found. Please complete your profile."));
        
        if (profile.getIsVerified() == null || !profile.getIsVerified()) {
            throw new RuntimeException("User not verified. Please complete profile first.");
        }
        
        if (!Boolean.TRUE.equals(bookingDTO.getWithDriver()) && (profile.getDrivingLicenseNo() == null || profile.getDrivingLicenseNo().isEmpty())) {
            throw new RuntimeException("Driving License is required for self-drive.");
        }

        User driver = null;
        DriverProfile driverProfile = null;

        if (Boolean.TRUE.equals(bookingDTO.getWithDriver())) {
            boolean isPremium = Boolean.TRUE.equals(bookingDTO.getPremiumDriver());
            List<DriverProfile> availableDrivers;
            
            if (isPremium) {
                availableDrivers = driverProfileRepository.findByStatusAndTransmissionAndRatingGreaterThanEqual("AVAILABLE", car.getTransmission(), 4.5);
                if (availableDrivers.isEmpty()) throw new RuntimeException("premium drivers isn't available all busy if u want book later or standerd driver");
            } else {
                availableDrivers = driverProfileRepository.findByStatusAndTransmissionAndRatingLessThan("AVAILABLE", car.getTransmission(), 4.5);
                if (availableDrivers.isEmpty()) {
                    availableDrivers = driverProfileRepository.findByStatusAndTransmissionAndRatingGreaterThanEqual("AVAILABLE", car.getTransmission(), 0.0);
                }
                if (availableDrivers.isEmpty()) throw new RuntimeException("No drivers available for this transmission.");
            }
            
            // Find a driver who is NOT booked for these dates
            for (DriverProfile dp : availableDrivers) {
                List<Booking> driverOverlaps = bookingRepository.findOverlappingBookingsForDriver(
                        dp.getUser(), Arrays.asList("PENDING", "CONFIRMED"), bookingDTO.getStartDate(), bookingDTO.getEndDate());
                if (driverOverlaps.isEmpty()) {
                    driverProfile = dp;
                    driver = dp.getUser();
                    break;
                }
            }

            if (driverProfile == null) {
                throw new RuntimeException("All suitable drivers are booked for your selected dates. Try different dates or self-drive.");
            }
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate start = LocalDate.parse(bookingDTO.getStartDate(), formatter);
        LocalDate end = LocalDate.parse(bookingDTO.getEndDate(), formatter);
        long days = ChronoUnit.DAYS.between(start, end);
        if (days == 0) days = 1;

        double carCost = car.getPricePerDay() * days;
        double driverCost = 0.0;
        if (driverProfile != null) {
            driverCost = (Boolean.TRUE.equals(bookingDTO.getPremiumDriver()) ? 5000.0 : 3000.0) * days;
        }

        double totalPrice = carCost + driverCost;

        Booking booking = new Booking();
        booking.setBookingId(UUID.randomUUID().toString());
        booking.setCar(car);
        booking.setCustomer(customerUser);
        booking.setUser(customerUser); 
        booking.setDriver(driver);
        booking.setStartDate(bookingDTO.getStartDate());
        booking.setEndDate(bookingDTO.getEndDate());
        booking.setWithDriver(bookingDTO.getWithDriver());
        booking.setPremiumDriver(bookingDTO.getPremiumDriver());
        booking.setTotalPrice(totalPrice);
        booking.setAmountPaid(0.0);
        booking.setBalanceDue(totalPrice);
        booking.setBookingStatus("PENDING");

        booking = bookingRepository.save(booking);

        emailService.sendBookingConfirmation(booking); // Simulate sending confirmation email

        return convertToFullDTO(booking);
    }

    public void completeBooking(String bookingId, String paymentMethod) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
        
        double balance = booking.getBalanceDue();
        if (balance <= 0) throw new RuntimeException("Balance is already paid.");

        // Create Payment Record for Admin manual action
        Payment payment = new Payment();
        payment.setPaymentId(UUID.randomUUID().toString());
        payment.setBooking(booking);
        payment.setPaymentType("FINAL_BALANCE");
        payment.setPaymentMethod(paymentMethod.toUpperCase());
        payment.setPaymentDate(LocalDate.now().toString());
        payment.setAmount(balance);
        paymentRepository.save(payment);

        booking.setAmountPaid(booking.getTotalPrice());
        booking.setBalanceDue(0.0);
        booking.setBookingStatus("COMPLETED_WITH_" + paymentMethod.toUpperCase());
        
        Car car = booking.getCar();
        if (car.getQuantity() != null) {
            car.setQuantity(car.getQuantity() + 1);
            carRepository.save(car);
        }
        
        // Free up the driver
        if (booking.getDriver() != null) {
            driverProfileRepository.findByUser(booking.getDriver()).ifPresent(dp -> {
                dp.setStatus("AVAILABLE");
                driverProfileRepository.save(dp);
            });
        }

        bookingRepository.save(booking);

        emailService.sendPaymentReceipt(booking, "FINAL_BALANCE", balance); // Send Email
    }

    public void cancelBooking(String bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
        if ("CANCELLED".equals(booking.getBookingStatus())) throw new RuntimeException("Already cancelled.");

        if ("CONFIRMED".equals(booking.getBookingStatus())) {
            Car car = booking.getCar();
            if (car.getQuantity() != null) {
                car.setQuantity(car.getQuantity() + 1);
                carRepository.save(car);
            }
            if (booking.getDriver() != null) {
                driverProfileRepository.findByUser(booking.getDriver()).ifPresent(dp -> {
                    dp.setStatus("AVAILABLE");
                    driverProfileRepository.save(dp);
                });
            }
        }

        booking.setBookingStatus("CANCELLED");
        bookingRepository.save(booking);
    }
}
