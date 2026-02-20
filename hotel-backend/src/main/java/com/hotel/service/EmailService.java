package com.hotel.service;

import com.hotel.model.Booking;
import com.hotel.model.Invoice;
import com.hotel.model.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    public void sendBookingConfirmation(Booking booking) {
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setTo(booking.getUser().getEmail());
            msg.setSubject("Booking Confirmed - " + booking.getConfirmationCode());
            msg.setText(String.format("""
                Dear %s,

                Your booking has been confirmed!

                Confirmation Code : %s
                Room              : %s (%s)
                Check-In          : %s
                Check-Out         : %s
                Total Amount      : ₹%.2f

                Thank you for choosing us!
                Hotel Management Team
                """,
                booking.getUser().getFirstName(),
                booking.getConfirmationCode(),
                booking.getRoom().getRoomNumber(),
                booking.getRoom().getRoomType().getTypeName(),
                booking.getCheckInDate(),
                booking.getCheckOutDate(),
                booking.getTotalAmount()
            ));
            mailSender.send(msg);
        } catch (Exception e) {
            log.error("Failed to send confirmation email for booking {}", booking.getBookingId(), e);
        }
    }

    public void sendInvoice(User user, Invoice invoice) {
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setTo(user.getEmail());
            msg.setSubject("Invoice - " + invoice.getBooking().getConfirmationCode());
            msg.setText(String.format("""
                Dear %s,

                Your invoice is ready.

                Booking Code    : %s
                Room Charges    : ₹%.2f
                Tax (18%%)       : ₹%.2f
                Total Amount    : ₹%.2f

                Thank you for staying with us!
                Hotel Management Team
                """,
                user.getFirstName(),
                invoice.getBooking().getConfirmationCode(),
                invoice.getRoomCharges(),
                invoice.getTaxAmount(),
                invoice.getTotalAmount()
            ));
            mailSender.send(msg);
        } catch (Exception e) {
            log.error("Failed to send invoice email for invoice {}", invoice.getInvoiceId(), e);
        }
    }
}
