package in.ns.main.controller;

import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import in.ns.main.dto.ProductRequestDTO;
import in.ns.main.dto.ProductResponseDTO;
import in.ns.main.dto.ProductReviewDTO;
import in.ns.main.dto.ProductReviewResponseDTO;
import in.ns.main.dto.ProductVariantDTO;
import in.ns.main.entity.Category;
import in.ns.main.entity.Product;
import in.ns.main.entity.User;
import in.ns.main.service.CategoryService;
import in.ns.main.service.ProductReviewService;
import in.ns.main.service.ProductService;
import in.ns.main.service.ProductVariantService;
import in.ns.main.service.UserService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

	private final ProductService productService;
	private final ProductVariantService variantService;
	private final ProductReviewService reviewService;
	private final CategoryService categoryService;
	private final UserService userService;

	/** Utility method to get currently logged-in user */
	private User getCurrentUser(UserDetails userDetails) {
		if (userDetails == null)
			throw new RuntimeException("Unauthorized: No user logged in");
		User user = userService.getUserByEmail(userDetails.getUsername());
		if (user == null)
			throw new RuntimeException(
					"User not found: " + userDetails.getUsername());
		return user;
	}

	// 1️⃣ List all products
	@GetMapping
	public ResponseEntity<?> listProducts(Pageable pageable) {
		Page<ProductResponseDTO> products = productService
				.getAllProducts(pageable);
		return ResponseEntity.ok(Map.of("message",
				"Products retrieved successfully", "data", products));
	}

	// 2️⃣ Search products
	@GetMapping("/search")
	public ResponseEntity<?> searchProducts(@RequestParam String keyword,
			Pageable pageable) {
		Page<ProductResponseDTO> products = productService
				.searchProducts(keyword, pageable);
		return ResponseEntity
				.ok(Map.of("message", "Search results", "data", products));
	}

	// 3️⃣ Get product by ID
	@GetMapping("/{id}")
	public ResponseEntity<?> getProduct(@PathVariable Long id) {
		return productService.getProductById(id)
				.map(product -> ResponseEntity.ok(
						Map.of("message", "Product found", "data", product)))
				.orElseGet(() -> ResponseEntity.status(404).body(
						Map.of("message", "No product found with id " + id)));
	}

	// 4️⃣ Create product (Admin only)
	@PostMapping("/create")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<?> createProduct(@RequestBody ProductRequestDTO dto) {
		Category category = null;
		// 1. Resolve Category
		if (dto.getCategoryName() != null) {
			category = categoryService.findByName(dto.getCategoryName())
					.orElseGet(() -> {
						Category newCat = new Category();
						newCat.setName(dto.getCategoryName());
						newCat.setDescription(dto.getCategoryDescription());
						return categoryService.save(newCat);
					});
		}

		// 2. Create the Product and get the DTO response
		ProductResponseDTO savedProductDto = productService
				.createProductWithCategory(dto, category);

		// 3. Add variants
		if (dto.getVariants() != null && !dto.getVariants().isEmpty()) {

			// 💡 FIX: Fetch the Product Entity using the ID from the DTO
			Product productEntity = productService
					.getProductEntityById(savedProductDto.getId())
					.orElseThrow(() -> new RuntimeException(
							"Product entity not found after creation."));

			for (ProductVariantDTO variantDTO : dto.getVariants()) {
				// Use the actual Product Entity (not the DTO) for variant
				// creation
				variantService.createVariant(variantDTO, productEntity);
			}
		}

		return ResponseEntity.ok(Map.of("message",
				"Product created successfully", "data", savedProductDto));
	}

	// 5️⃣ Update product (Admin only)
	@PutMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<?> updateProduct(@PathVariable Long id,
			@RequestBody ProductRequestDTO dto) {
		Category category = null;
		// 1. Resolve Category
		if (dto.getCategoryName() != null) {
			category = categoryService.findByName(dto.getCategoryName())
					.orElseGet(() -> {
						Category newCat = new Category();
						newCat.setName(dto.getCategoryName());
						newCat.setDescription(dto.getCategoryDescription());
						return categoryService.save(newCat);
					});
		}

		// 2. Update the Product entity (NOTE: We discard the returned DTO here)
		productService.updateProductWithCategory(id, dto, category); // 💡
																		// CHANGE
																		// 1:
																		// Call
																		// and
																		// ignore
																		// DTO

		// 3. Update variants: delete old, add new
		if (dto.getVariants() != null) {
			// This explicitly deletes all variants linked to the product ID
			variantService.deleteByProductId(id);

			// Fetch the Product Entity for linking variants
			Product productEntity = productService.getProductEntityById(id)
					.orElseThrow(() -> new RuntimeException(
							"Product entity not found for update."));

			for (ProductVariantDTO variantDTO : dto.getVariants()) {
				// Use the actual Product Entity to create new variants
				variantService.createVariant(variantDTO, productEntity);
			}
		}

		// 4. RETRIEVE THE FINAL, FULLY UPDATED DTO
		// Use the eager-fetching service method (getProductById) for the final
		// response
		ProductResponseDTO finalProductDto = productService.getProductById(id)
				.orElseThrow(() -> new RuntimeException(
						"Product entity not found after update."));

		return ResponseEntity.ok(Map.of("message",
				"Product updated successfully", "data", finalProductDto)); // 💡
																			// CHANGE
																			// 2:
																			// Return
																			// the
																			// final
																			// DTO
	}

	// 6️⃣ Add review (Logged-in users)
	@PostMapping("/{id}/review")
	public ResponseEntity<?> addReview(@PathVariable Long id,
			@RequestBody ProductReviewDTO dto,
			@AuthenticationPrincipal UserDetails userDetails) {
		User user = getCurrentUser(userDetails);
		ProductReviewResponseDTO review = reviewService.addReview(id, dto,
				user);
		return ResponseEntity.ok(
				Map.of("message", "Review added successfully", "data", review));
	}

	// 7️⃣ Delete product (Admin only)
	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<?> deleteProduct(@PathVariable Long id) {
		// NOTE: Deleting variants and reviews via Service is good,
		// but the `deleteProduct` in the service already handles this
		// via `orphanRemoval=true` in the Product entity, but explicit
		// service calls are safer for complex scenarios.
		variantService.deleteByProductId(id);
		reviewService.deleteByProductId(id);
		productService.deleteProduct(id);
		return ResponseEntity
				.ok(Map.of("message", "Product deleted successfully"));
	}

	@GetMapping("/filter")
	public ResponseEntity<?> filterProducts(
			@RequestParam(required = false) String category,
			@RequestParam(required = false) Double minPrice,
			@RequestParam(required = false) Double maxPrice,
			@RequestParam(required = false) String brand, Pageable pageable) {

		Page<ProductResponseDTO> products = productService
				.filterProducts(category, minPrice, maxPrice, brand, pageable);
		return ResponseEntity.ok(Map.of("message",
				"Filtered products retrieved successfully", "data", products));
	}

}