package cared.controller;

import cared.dto.ReviewRequest;
import cared.model.Review;
import cared.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/reviews")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping
    public ResponseEntity<Review> submit(@RequestBody ReviewRequest req) {
        return ResponseEntity.ok(reviewService.submitReview(req));
    }

    @GetMapping("/caretaker/{caretakerId}")
    public ResponseEntity<List<Review>> getByCaretaker(@PathVariable Long caretakerId) {
        return ResponseEntity.ok(reviewService.getReviewsByCaretaker(caretakerId));
    }
}