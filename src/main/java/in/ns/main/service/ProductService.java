package in.ns.main.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import in.ns.main.dto.ProductRequestDTO;
import in.ns.main.dto.ProductResponseDTO;
import in.ns.main.entity.Category;
import in.ns.main.entity.Product;

public interface ProductService {

	// ✅ Create product with category
	ProductResponseDTO createProductWithCategory(ProductRequestDTO dto,
			Category category);

	// ✅ Update product with category
	ProductResponseDTO updateProductWithCategory(Long id, ProductRequestDTO dto,
			Category category);

	// ✅ Retrieve raw Product entity (useful for variants)
	Optional<Product> getProductEntityById(Long id);

	// ✅ Delete product by ID
	void deleteProduct(Long id);

	// ✅ Get product by ID (DTO)
	Optional<ProductResponseDTO> getProductById(Long id);

	// ✅ Get all products (pagination + sorting)
	Page<ProductResponseDTO> getAllProducts(Pageable pageable);

	// ✅ Search by keyword (title, description, etc.)
	Page<ProductResponseDTO> searchProducts(String keyword, Pageable pageable);

	// ✅ Create product entity (used internally)
	Product createProductEntity(ProductRequestDTO dto);

	// ✅ Filter products by category, brand, and price range
	Page<ProductResponseDTO> filterProducts(String category, Double minPrice,
			Double maxPrice, String brand, Pageable pageable);

	// ------------------------------------------------------------------------
	// 🧩 INVENTORY / STOCK MANAGEMENT FEATURES
	// ------------------------------------------------------------------------

	// ✅ Decrease stock after order placement or payment success
	void decreaseStock(Long productId, int quantity);

	// ✅ Increase stock (e.g., after product return or refund)
	void increaseStock(Long productId, int quantity);

	// ✅ Get products below stock threshold (for admin alerts)
	List<Product> getLowStockProducts(int threshold);

	// ✅ Validate if product is available in stock (used by CartService)
	boolean isProductInStock(Long productId, int quantity);
}
