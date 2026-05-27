package cared.repository;

import cared.model.Booking;
import cared.model.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByFamilyId(Long familyId);
    List<Booking> findByCaretakerId(Long caretakerId);
    List<Booking> findByStatus(BookingStatus status);
}