package cared.service;

import cared.dto.ReviewRequest;
import cared.model.*;
import cared.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final CaretakerRepository caretakerRepository;

    public Review submitReview(ReviewRequest req) {
        if (req.getRating() < 1 || req.getRating() > 5) {
            throw new RuntimeException("Rating must be between 1 and 5!");
        }

        User family = userRepository.findById(req.getFamilyUserId())
            .orElseThrow(() -> new RuntimeException("User not found!"));

        Caretaker caretaker = caretakerRepository.findById(req.getCaretakerId())
            .orElseThrow(() -> new RuntimeException("Caretaker not found!"));

        Review review = new Review();
        review.setFamily(family);
        review.setCaretaker(caretaker);
        review.setRating(req.getRating());
        review.setComment(req.getComment());
        reviewRepository.save(review);

        Double avg = reviewRepository.findAverageRatingByCaretakerId(req.getCaretakerId());
        caretaker.setAverageRating(avg);
        caretakerRepository.save(caretaker);

        return review;
    }

    public List<Review> getReviewsByCaretaker(Long caretakerId) {
        return reviewRepository.findByCaretakerId(caretakerId);
    }
}