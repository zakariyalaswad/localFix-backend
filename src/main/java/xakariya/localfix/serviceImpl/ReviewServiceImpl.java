package xakariya.localfix.serviceImpl;

import org.springframework.stereotype.Service;
import xakariya.localfix.Entity.Review;
import xakariya.localfix.Repositories.ProviderRepository;
import xakariya.localfix.Repositories.ReviewRepository;
import xakariya.localfix.Repositories.UserRepository;
import xakariya.localfix.dto.ReviewForm;
import xakariya.localfix.service.ReviewService;

import java.util.Comparator;
import java.util.List;

@Service
public class ReviewServiceImpl implements ReviewService {
    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final ProviderRepository providerRepository;

    public ReviewServiceImpl(ReviewRepository reviewRepository, UserRepository userRepository, ProviderRepository providerRepository) {
        this.reviewRepository = reviewRepository;
        this.userRepository = userRepository;
        this.providerRepository = providerRepository;
    }

    @Override
    public Review create(ReviewForm form) {
        Review review = new Review();
        applyForm(review, form);
        return reviewRepository.save(review);
    }

    @Override
    public Review update(Long id, ReviewForm form) {
        Review review = findById(id);
        applyForm(review, form);
        return reviewRepository.save(review);
    }

    @Override
    public void delete(Long id) {
        reviewRepository.delete(findById(id));
    }

    @Override
    public Review findById(Long id) {
        return reviewRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Review not found"));
    }

    @Override
    public List<Review> findAll() {
        return reviewRepository.findAll().stream()
                .sorted(Comparator.comparing(Review::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    @Override
    public List<Review> search(String keyword) {
        String value = keyword == null ? "" : keyword.trim().toLowerCase();
        if (value.isEmpty()) {
            return findAll();
        }
        return findAll().stream()
                .filter(review -> contains(review.getComment(), value)
                        || contains(review.getClient() == null ? null : review.getClient().getFullName(), value)
                        || contains(review.getProvider() == null || review.getProvider().getUser() == null ? null : review.getProvider().getUser().getFullName(), value))
                .toList();
    }

    @Override
    public ReviewForm toForm(Review review) {
        ReviewForm form = new ReviewForm();
        form.setId(review.getId());
        form.setRating(review.getRating());
        form.setComment(review.getComment());
        form.setClientId(review.getClient() == null ? null : review.getClient().getId());
        form.setProviderId(review.getProvider() == null ? null : review.getProvider().getId());
        return form;
    }

    private void applyForm(Review review, ReviewForm form) {
        review.setRating(form.getRating());
        review.setComment(form.getComment());
        review.setClient(userRepository.findById(form.getClientId()).orElseThrow(() -> new IllegalArgumentException("Client not found")));
        review.setProvider(providerRepository.findById(form.getProviderId()).orElseThrow(() -> new IllegalArgumentException("Provider not found")));
    }

    private boolean contains(String source, String value) {
        return source != null && source.toLowerCase().contains(value);
    }
}
