package xakariya.localfix.service;

import xakariya.localfix.Entity.Review;
import xakariya.localfix.dto.ReviewForm;

import java.util.List;

public interface ReviewService {
    Review create(ReviewForm form);
    Review update(Long id, ReviewForm form);
    void delete(Long id);
    Review findById(Long id);
    List<Review> findAll();
    List<Review> search(String keyword);
    ReviewForm toForm(Review review);
}
