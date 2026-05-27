package cared.repository;

import cared.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByCaretakerId(Long caretakerId);
    List<Review> findByFamilyId(Long familyId);

    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.caretaker.id = :caretakerId")
    Double findAverageRatingByCaretakerId(Long caretakerId);
}