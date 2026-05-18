package edu.icet.controller;

import edu.icet.model.dto.BookingDTO;
import edu.icet.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @GetMapping("/my/{customerId}")
    public List<BookingDTO> getMyBookings(@PathVariable String customerId) {
        return bookingService.getMyBookings(customerId);
    }

    @GetMapping("/driver/{driverId}")
    public List<BookingDTO> getDriverBookings(@PathVariable String driverId) {
        return bookingService.getDriverBookings(driverId);
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public List<BookingDTO> getAllBookings() {
        return bookingService.getAllBookings();
    }

    @PostMapping("/create")
    public BookingDTO createBooking(@RequestBody BookingDTO bookingDTO) {
        return bookingService.createBooking(bookingDTO);
    }

    @PostMapping("/{id}/cancel")
    public void cancelBooking(@PathVariable String id) {
        bookingService.cancelBooking(id);
    }

    @PostMapping("/{id}/complete")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public void completeBooking(@PathVariable String id, @RequestParam String paymentMethod) {
        bookingService.completeBooking(id, paymentMethod);
    }
}
