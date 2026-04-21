package com.example.covoiturage.Controller;

import com.example.covoiturage.Model.Review;
import com.example.covoiturage.Model.Ride;
import com.example.covoiturage.Service.ReviewsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
public class ReviewsController {
    private final ReviewsService reviewsService;

    public ReviewsController(ReviewsService reviewsService) {
        this.reviewsService = reviewsService;
    }

    @GetMapping("/get/{itemId}")
    public ResponseEntity<List<Review>> getReviews(@PathVariable Long itemId) {
        List<Review> reviews = reviewsService.getReviewsByItemId(itemId);
        return ResponseEntity.ok(reviews);
    }

    @PostMapping("create/{itemId}")
    public ResponseEntity<Review> addReview(@PathVariable Long itemId, @RequestBody Review review) {
        Review createdReview = reviewsService.addReview(itemId, review);
        return ResponseEntity.ok(createdReview);
    }
    @GetMapping("/getAll")
    public ResponseEntity<List<Review>> getAllReviews() {
       List<Review> reviews;
       reviews=reviewsService.getAllReviews();
       return ResponseEntity.ok(reviews);
    }
    @DeleteMapping("/delete/{itemId}")
    public ResponseEntity<Review> deleteReview(@PathVariable Long itemId) {
         reviewsService.deleteReview(itemId);
         return ResponseEntity.ok().build();
    }
}

