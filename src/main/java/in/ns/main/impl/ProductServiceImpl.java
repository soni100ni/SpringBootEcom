package in.ns.main.impl;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import in.ns.main.dto.ProductRequestDTO;
import in.ns.main.dto.ProductResponseDTO;
import in.ns.main.dto.ProductReviewResponseDTO;
import in.ns.main.dto.ProductVariantResponseDTO;
import in.ns.main.entity.Category;
import in.ns.main.entity.Product;
import in.ns.main.entity.ProductReview;
import in.ns.main.entity.ProductStatus;
import in.ns.main.entity.ProductVariant;
import in.ns.main.repository.ProductRepository;
import in.ns.main.service.ProductReviewService;
import in.ns.main.service.ProductService;
import in.ns.main.service.ProductVariantService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

	private final ProductRepository productRepository;
	private final ProductVariantService variantService;
	private final ProductReviewService reviewService;

	private static final int STOCK_THRESHOLD = 5; // 👈 below this -> "Limited
													// Stock"

	// --- Product CRUD with Category ---
	@Override
	public ProductResponseDTO createProductWithCategory(ProductRequestDTO dto,
			Category category) {
		Product product = mapToEntity(dto, new Product(), category);
		updateStockStatus(product);
		Product saved = productRepository.save(product);
		return mapToDTO(saved);
	}

	@Override
	public ProductResponseDTO updateProductWithCategory(Long id,
			ProductRequestDTO dto, Category category) {
		Product existing = productRepository.findById(id).orElseThrow(
				() -> new RuntimeException("Product not found with ID: " + id));

		existing = mapToEntity(dto, existing, category);
		updateStockStatus(existing);
		Product updated = productRepository.save(existing);
		return mapToDTO(updated);
	}

	@Override
	public void deleteProduct(Long id) {
		Product product = productRepository.findById(id).orElseThrow(
				() -> new RuntimeException("Product not found with ID: " + id));
		variantService.deleteByProductId(id);
		reviewService.deleteByProductId(id);
		productRepository.delete(product);
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<ProductResponseDTO> getProductById(Long id) {
		return productRepository.findByIdWithVariantsAndReviews(id)
				.map(this::mapToDTO);
	}

	@Override
	public Page<ProductResponseDTO> getAllProducts(Pageable pageable) {
		Page<Product> products = productRepository.findAll(pageable);
		return new PageImpl<>(
				products.getContent().stream().map(this::mapToDTO)
						.collect(Collectors.toList()),
				pageable, products.getTotalElements());
	}

	@Override
	public Page<ProductResponseDTO> searchProducts(String keyword,
			Pageable pageable) {
		Page<Product> products = productRepository
				.findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCaseOrCategory_NameContainingIgnoreCase(
						keyword, keyword, keyword, pageable);
		return new PageImpl<>(
				products.getContent().stream().map(this::mapToDTO)
						.collect(Collectors.toList()),
				pageable, products.getTotalElements());
	}

	// --- Mapping Methods ---
	private ProductResponseDTO mapToDTO(Product product) {
		ProductResponseDTO dto = new ProductResponseDTO();
		dto.setId(product.getId());
		dto.setName(product.getName());
		dto.setDescription(product.getDescription());
		dto.setPrice(product.getPrice());
		dto.setStock(product.getStock());
		dto.setImageUrl(product.getImageUrl());

		if (product.getCategory() != null) {
			dto.setCategoryName(product.getCategory().getName());
			dto.setCategoryDescription(product.getCategory().getDescription());
		}

		List<ProductVariantResponseDTO> variantDTOs = (product
				.getVariants() != null)
						? product.getVariants().stream()
								.map(this::mapVariantToDTO)
								.collect(Collectors.toList())
						: List.of();
		dto.setVariants(variantDTOs);

		List<ProductReviewResponseDTO> reviewDTOs = (product
				.getReviews() != null)
						? product.getReviews().stream()
								.map(this::mapReviewToDTO)
								.collect(Collectors.toList())
						: List.of();
		dto.setReviews(reviewDTOs);

		return dto;
	}

	private ProductVariantResponseDTO mapVariantToDTO(ProductVariant variant) {
		ProductVariantResponseDTO dto = new ProductVariantResponseDTO();
		dto.setId(variant.getId());
		dto.setSize(variant.getSize());
		dto.setColor(variant.getColor());
		dto.setPrice(variant.getPrice());
		dto.setStock(variant.getStock());
		return dto;
	}

	private ProductReviewResponseDTO mapReviewToDTO(ProductReview review) {
		ProductReviewResponseDTO dto = new ProductReviewResponseDTO();
		dto.setId(review.getId());
		dto.setReviewerName(review.getReviewerName());
		dto.setReviewComment(review.getReviewComment());
		dto.setReviewRating(review.getReviewRating());
		return dto;
	}

	private Product mapToEntity(ProductRequestDTO dto, Product product,
			Category category) {
		product.setName(dto.getName());
		product.setDescription(dto.getDescription());
		product.setPrice(dto.getPrice());
		product.setStock(dto.getStock());
		product.setImageUrl(dto.getImageUrl());
		product.setCategory(category);
		return product;
	}

	@Override
	public Product createProductEntity(ProductRequestDTO dto) {
		Product product = new Product();
		product.setName(dto.getName());
		product.setDescription(dto.getDescription());
		product.setPrice(dto.getPrice());
		product.setStock(dto.getStock());
		product.setImageUrl(dto.getImageUrl());
		updateStockStatus(product);
		return productRepository.save(product);
	}

	@Override
	public Optional<Product> getProductEntityById(Long id) {
		return productRepository.findById(id);
	}

	@Override
	public Page<ProductResponseDTO> filterProducts(String category,
			Double minPrice, Double maxPrice, String brand, Pageable pageable) {
		Page<Product> products = productRepository.filterProducts(category,
				minPrice, maxPrice, pageable);
		return new PageImpl<>(
				products.getContent().stream().map(this::mapToDTO)
						.collect(Collectors.toList()),
				pageable, products.getTotalElements());
	}

	// ------------------------------------------------------------------------
	// 🧩 INVENTORY / STOCK MANAGEMENT IMPLEMENTATION
	// ------------------------------------------------------------------------

	@Override
	@Transactional
	public void decreaseStock(Long productId, int quantity) {
		Product product = productRepository.findById(productId)
				.orElseThrow(() -> new RuntimeException("Product not found"));
		if (product.getStock() < quantity) {
			throw new RuntimeException(
					"Insufficient stock for product: " + product.getName());
		}
		product.setStock(product.getStock() - quantity);
		updateStockStatus(product);
		productRepository.save(product);
	}

	@Override
	@Transactional
	public void increaseStock(Long productId, int quantity) {
		Product product = productRepository.findById(productId)
				.orElseThrow(() -> new RuntimeException("Product not found"));
		product.setStock(product.getStock() + quantity);
		updateStockStatus(product);
		productRepository.save(product);
	}

	@Override
	public List<Product> getLowStockProducts(int threshold) {
		return productRepository.findByStockLessThanEqual(threshold);
	}

	@Override
	public boolean isProductInStock(Long productId, int quantity) {
		return productRepository.findById(productId)
				.map(p -> p.getStock() >= quantity).orElse(false);
	}

	// ✅ Helper: update stock status based on thresholds
	private void updateStockStatus(Product product) {
		if (product.getStock() == null) {
			product.setProductStatus(ProductStatus.OUT_OF_STOCK);
			return;
		}

		if (product.getStock() == 0) {
			product.setProductStatus(ProductStatus.OUT_OF_STOCK);
		} else if (product.getStock() <= STOCK_THRESHOLD) {
			product.setProductStatus(ProductStatus.LIMITED_STOCK);
		} else {
			product.setProductStatus(ProductStatus.IN_STOCK);
		}
	}
}
