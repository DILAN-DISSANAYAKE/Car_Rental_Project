package edu.icet.service;

import edu.icet.model.entity.Booking;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    public void sendBookingConfirmation(Booking booking) {
        System.out.println("==================================================");
        System.out.println("📧 SIMULATED EMAIL NOTIFICATION sent to: " + booking.getCustomer().getEmail());
        System.out.println("Subject: Your Booking is PENDING - #" + booking.getBookingId().substring(0, 8));
        System.out.println("Body:");
        System.out.println("Dear " + booking.getCustomer().getName() + ",");
        System.out.println("Your booking for " + booking.getCar().getBrand() + " " + booking.getCar().getModel() + " has been recorded.");
        System.out.println("Dates: " + booking.getStartDate() + " to " + booking.getEndDate());
        System.out.println("Please pay the 20% advance of Rs. " + (booking.getTotalPrice() * 0.20) + " to confirm your booking.");
        System.out.println("Thank you for choosing CarRental!");
        System.out.println("==================================================");
    }

    public void sendPaymentReceipt(Booking booking, String paymentType, double amount) {
        System.out.println("==================================================");
        System.out.println("📧 SIMULATED EMAIL NOTIFICATION sent to: " + booking.getCustomer().getEmail());
        System.out.println("Subject: Payment Receipt (" + paymentType + ") - #" + booking.getBookingId().substring(0, 8));
        System.out.println("Body:");
        System.out.println("Dear " + booking.getCustomer().getName() + ",");
        System.out.println("We have successfully received your " + paymentType + " payment of Rs. " + amount + ".");
        System.out.println("Current Booking Status: " + booking.getBookingStatus());
        System.out.println("Remaining Balance: Rs. " + booking.getBalanceDue());
        System.out.println("Thank you for choosing CarRental!");
        System.out.println("==================================================");
    }
}
