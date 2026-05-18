package edu.icet.service;

import edu.icet.model.dto.PaymentDTO;
import edu.icet.model.entity.Booking;
import edu.icet.model.entity.Car;
import edu.icet.model.entity.Payment;
import edu.icet.repository.BookingRepository;
import edu.icet.repository.CarRepository;
import edu.icet.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;
    private final CarRepository carRepository;
    private final EmailService emailService;

    public PaymentDTO paySecurityDeposit(PaymentDTO paymentDTO) {
        Booking booking = bookingRepository.findById(paymentDTO.getBookingId())
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        double depositAmount = booking.getTotalPrice() * 0.20;

        if (!"PENDING".equals(booking.getBookingStatus())) {
            throw new RuntimeException("Booking is not in PENDING status.");
        }

        if (paymentDTO.getAmount() < depositAmount) {
            throw new RuntimeException("Insufficient amount for security deposit.");
        }

        Car car = booking.getCar();
        if (car.getQuantity() != null && car.getQuantity() > 0) {
            car.setQuantity(car.getQuantity() - 1);
            carRepository.save(car);
        }

        Payment payment = new Payment();
        payment.setPaymentId(UUID.randomUUID().toString());
        payment.setBooking(booking);
        payment.setPaymentType("DEPOSIT");
        payment.setPaymentMethod(paymentDTO.getPaymentMethod());
        payment.setPaymentDate(LocalDate.now().toString());
        payment.setAmount(paymentDTO.getAmount());
        paymentRepository.save(payment);

        booking.setAmountPaid(booking.getAmountPaid() + paymentDTO.getAmount());
        booking.setBalanceDue(booking.getTotalPrice() - booking.getAmountPaid());
        booking.setBookingStatus("CONFIRMED");
        bookingRepository.save(booking);

        emailService.sendPaymentReceipt(booking, "DEPOSIT", paymentDTO.getAmount());

        PaymentDTO response = new PaymentDTO();
        response.setPaymentId(payment.getPaymentId());
        response.setBookingId(booking.getBookingId());
        response.setAmount(payment.getAmount());
        return response;
    }

    public PaymentDTO payBalance(PaymentDTO paymentDTO) {
        Booking booking = bookingRepository.findById(paymentDTO.getBookingId())
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        if (!"CONFIRMED".equals(booking.getBookingStatus())) {
            throw new RuntimeException("Booking is not CONFIRMED.");
        }
        
        if (booking.getBalanceDue() <= 0) {
            throw new RuntimeException("Balance is already paid.");
        }

        Payment payment = new Payment();
        payment.setPaymentId(UUID.randomUUID().toString());
        payment.setBooking(booking);
        payment.setPaymentType("BALANCE");
        payment.setPaymentMethod(paymentDTO.getPaymentMethod());
        payment.setPaymentDate(LocalDate.now().toString());
        payment.setAmount(paymentDTO.getAmount());
        paymentRepository.save(payment);

        booking.setAmountPaid(booking.getAmountPaid() + paymentDTO.getAmount());
        booking.setBalanceDue(0.0);
        booking.setBookingStatus("COMPLETED_ONLINE");

        Car car = booking.getCar();
        if (car != null && car.getQuantity() != null) {
            car.setQuantity(car.getQuantity() + 1);
            carRepository.save(car);
        }

        bookingRepository.save(booking);

        emailService.sendPaymentReceipt(booking, "BALANCE", paymentDTO.getAmount()); // Send Email

        PaymentDTO response = new PaymentDTO();
        response.setPaymentId(payment.getPaymentId());
        response.setBookingId(booking.getBookingId());
        response.setAmount(payment.getAmount());
        return response;
    }
}
