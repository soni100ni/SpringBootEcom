package in.ns.main.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import in.ns.main.dto.ProductReviewDTO;
import in.ns.main.dto.ProductReviewResponseDTO;
import in.ns.main.entity.Product;
import in.ns.main.entity.ProductReview;
import in.ns.main.entity.User;
import in.ns.main.repository.ProductRepository;
import in.ns.main.repository.ProductReviewRepository;
import in.ns.main.service.ProductReviewService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductReviewServiceImpl implements ProductReviewService {

	private final ProductReviewRepository reviewRepository;
	private final ProductRepository productRepository;

	@Override
	@Transactional
	public ProductReviewResponseDTO addReview(Long productId,
			ProductReviewDTO dto, User user) {
		Product product = productRepository.findById(productId)
				.orElseThrow(() -> new RuntimeException(
						"Product not found with id: " + productId));

		ProductReview review = new ProductReview();
		review.setReviewerName(user.getUsername());
		review.setReviewComment(dto.getReviewComment());
		review.setReviewRating(dto.getReviewRating());
		review.setProduct(product);
		review.setUser(user);

		review = reviewRepository.save(review);

		// Map to DTO
		ProductReviewResponseDTO responseDTO = new ProductReviewResponseDTO();
		responseDTO.setId(review.getId());
		responseDTO.setReviewerName(review.getReviewerName());
		responseDTO.setReviewComment(review.getReviewComment());
		responseDTO.setReviewRating(review.getReviewRating());

		return responseDTO;
	}

	@Override
	@Transactional
	public ProductReview updateReview(Long reviewId, ProductReviewDTO dto) {
		ProductReview existing = reviewRepository.findById(reviewId)
				.orElseThrow(() -> new RuntimeException(
						"Review not found with id: " + reviewId));

		existing.setReviewComment(dto.getReviewComment());
		existing.setReviewRating(dto.getReviewRating());

		return reviewRepository.save(existing);
	}

	@Override
	@Transactional
	public void deleteReview(Long reviewId) {
		ProductReview existing = reviewRepository.findById(reviewId)
				.orElseThrow(() -> new RuntimeException(
						"Review not found with id: " + reviewId));
		reviewRepository.delete(existing);
	}

	@Override
	@Transactional
	public void deleteByProductId(Long productId) {
		List<ProductReview> reviews = reviewRepository
				.findByProduct_Id(productId);
		reviewRepository.deleteAll(reviews);
	}

	@Override
	public List<ProductReview> getReviewsByProduct(Long productId) {
		return reviewRepository.findByProduct_Id(productId);
	}
}
