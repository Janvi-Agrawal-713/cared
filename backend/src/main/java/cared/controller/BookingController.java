package cared.controller;

import cared.dto.BookingRequest;
import cared.model.Booking;
import cared.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @PostMapping
    public ResponseEntity<Booking> create(@RequestBody BookingRequest req) {
        return ResponseEntity.ok(bookingService.createBooking(req));
    }

    @GetMapping("/family/{familyId}")
    public ResponseEntity<List<Booking>> getByFamily(@PathVariable Long familyId) {
        return ResponseEntity.ok(bookingService.getBookingsByFamily(familyId));
    }

    @GetMapping("/caretaker/{caretakerId}")
    public ResponseEntity<List<Booking>> getByCaretaker(@PathVariable Long caretakerId) {
        return ResponseEntity.ok(bookingService.getBookingsByCaretaker(caretakerId));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<Booking> updateStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        return ResponseEntity.ok(bookingService.updateStatus(id, status));
    }
}