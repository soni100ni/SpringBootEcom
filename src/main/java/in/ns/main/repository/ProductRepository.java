package in.ns.main.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import in.ns.main.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {

	@Query("SELECT p FROM Product p " + "LEFT JOIN FETCH p.variants "
			+ "LEFT JOIN FETCH p.reviews " + "WHERE p.id = :id")
	Optional<Product> findByIdWithVariantsAndReviews(@Param("id") Long id);

	Page<Product> findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCaseOrCategory_NameContainingIgnoreCase(
			String name, String description, String categoryName,
			Pageable pageable);

	List<Product> findByCategory_Name(String categoryName);

	@Query("""
			SELECT p FROM Product p
			WHERE (:category IS NULL OR LOWER(p.category.name) = LOWER(:category))
			AND (:minPrice IS NULL OR p.price >= :minPrice)
			AND (:maxPrice IS NULL OR p.price <= :maxPrice)
			""")
	Page<Product> filterProducts(@Param("category") String category,
			@Param("minPrice") Double minPrice,
			@Param("maxPrice") Double maxPrice, Pageable pageable);

	// 🆕 For Stock Threshold Alerts
	List<Product> findByStockLessThanEqual(int threshold);
}
