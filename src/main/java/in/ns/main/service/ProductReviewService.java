package in.ns.main.service;

import java.util.List;

import in.ns.main.dto.ProductReviewDTO;
import in.ns.main.dto.ProductReviewResponseDTO;
import in.ns.main.entity.ProductReview;
import in.ns.main.entity.User;

public interface ProductReviewService {

	ProductReviewResponseDTO addReview(Long productId, ProductReviewDTO dto,
			User user);

	ProductReview updateReview(Long reviewId, ProductReviewDTO dto);

	void deleteReview(Long reviewId);

	void deleteByProductId(Long productId);

	List<ProductReview> getReviewsByProduct(Long productId);
}
