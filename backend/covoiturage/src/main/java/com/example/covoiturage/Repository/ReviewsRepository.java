package com.example.covoiturage.Repository;

import com.example.covoiturage.Model.Review;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReviewsRepository extends JpaRepository<Review, Long> {
    List<Review> findByItemId(Long itemId);

}
