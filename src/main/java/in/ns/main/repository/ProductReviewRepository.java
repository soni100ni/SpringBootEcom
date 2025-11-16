package in.ns.main.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import in.ns.main.entity.ProductReview;

public interface ProductReviewRepository
		extends
			JpaRepository<ProductReview, Long> {

	// Correct method to fetch all reviews for a given product ID
	List<ProductReview> findByProduct_Id(Long productId);
}
