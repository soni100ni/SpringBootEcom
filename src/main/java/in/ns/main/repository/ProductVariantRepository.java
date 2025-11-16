package in.ns.main.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import in.ns.main.entity.ProductVariant;

public interface ProductVariantRepository
		extends
			JpaRepository<ProductVariant, Long> {

	// Used by ProductVariantServiceImpl.deleteByProductId and
	// getVariantsByProduct
	List<ProductVariant> findByProduct_Id(Long productId);
}