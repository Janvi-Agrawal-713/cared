package cared.service;

import cared.dto.BookingRequest;
import cared.model.*;
import cared.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final CaretakerRepository caretakerRepository;

    public Booking createBooking(BookingRequest req) {
        Caretaker caretaker = caretakerRepository.findById(req.getCaretakerId())
            .orElseThrow(() -> new RuntimeException("Caretaker not found!"));

        Booking booking = new Booking();

        // Family user is optional — may not always be passed from frontend
        if (req.getFamilyUserId() != null) {
            User family = userRepository.findById(req.getFamilyUserId())
                .orElseThrow(() -> new RuntimeException("User not found!"));
            booking.setFamily(family);
        }

        booking.setCaretaker(caretaker);
        booking.setStartDate(req.getStartDate());
        booking.setEndDate(req.getEndDate());
        booking.setTimeSlot(req.getTimeSlot());
        booking.setCareType(req.getCareType());
        booking.setNotes(req.getNotes());

        return bookingRepository.save(booking);
    }

    public List<Booking> getBookingsByFamily(Long familyId) {
        return bookingRepository.findByFamilyId(familyId);
    }

    public List<Booking> getBookingsByCaretaker(Long caretakerId) {
        return bookingRepository.findByCaretakerId(caretakerId);
    }

    public Booking updateStatus(Long bookingId, String status) {
        Booking booking = bookingRepository.findById(bookingId)
            .orElseThrow(() -> new RuntimeException("Booking not found!"));
        booking.setStatus(BookingStatus.valueOf(status.toUpperCase()));
        return bookingRepository.save(booking);
    }
}
