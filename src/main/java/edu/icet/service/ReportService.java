package edu.icet.service;

import edu.icet.model.dto.ReportDTO;
import edu.icet.model.entity.Booking;
import edu.icet.model.entity.DriverProfile;
import edu.icet.model.entity.Payment;
import edu.icet.repository.BookingRepository;
import edu.icet.repository.DriverProfileRepository;
import edu.icet.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;
    private final DriverProfileRepository driverProfileRepository;

    public ReportDTO generateReport() {
        ReportDTO report = new ReportDTO();

        String currentMonthPrefix = LocalDate.now().toString().substring(0, 7); // "YYYY-MM"
        List<Payment> allPayments = paymentRepository.findAll();
        double monthlyRevenue = allPayments.stream()
                .filter(p -> p.getPaymentDate() != null && p.getPaymentDate().startsWith(currentMonthPrefix))
                .mapToDouble(Payment::getAmount)
                .sum();
        report.setMonthlyRevenue(monthlyRevenue);

        List<Booking> allBookings = bookingRepository.findAll();
        String topCar = "N/A";
        if (!allBookings.isEmpty()) {
            Map<String, Long> carCounts = allBookings.stream()
                    .filter(b -> b.getCar() != null)
                    .collect(Collectors.groupingBy(b -> b.getCar().getBrand() + " " + b.getCar().getModel(), Collectors.counting()));
            
            topCar = carCounts.entrySet().stream()
                    .max(Map.Entry.comparingByValue())
                    .map(Map.Entry::getKey)
                    .orElse("N/A");
        }
        report.setMostBookedCar(topCar);

        List<DriverProfile> allDrivers = driverProfileRepository.findAll();
        String topDriver = "N/A";
        if (!allDrivers.isEmpty()) {
            DriverProfile best = allDrivers.stream()
                    .filter(d -> d.getRating() != null && d.getUser() != null)
                    .max((d1, d2) -> Double.compare(d1.getRating(), d2.getRating()))
                    .orElse(null);
            if (best != null) {
                topDriver = best.getUser().getName() + " (" + best.getRating() + "★)";
            }
        }
        report.setTopRatedDriver(topDriver);

        return report;
    }
}
