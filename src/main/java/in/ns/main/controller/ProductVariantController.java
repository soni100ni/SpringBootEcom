package in.ns.main.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import in.ns.main.dto.ProductVariantDTO;
import in.ns.main.entity.Product;
import in.ns.main.entity.ProductVariant;
import in.ns.main.service.ProductService; // Required for fetching the parent Product
import in.ns.main.service.ProductVariantService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/variants") // 💡 Changed base path to /api/variants
@RequiredArgsConstructor
public class ProductVariantController {

	private final ProductVariantService variantService;
	private final ProductService productService; // 💡 NEW INJECTION

	/**
	 * Retrieves all variants for a specific product. (Publicly accessible) GET
	 * /api/variants/product/{productId}
	 */
	@GetMapping("/product/{productId}")
	public ResponseEntity<?> getVariantsForProduct(
			@PathVariable Long productId) {
		List<ProductVariant> variants = variantService
				.getVariantsByProduct(productId);
		return ResponseEntity.ok(Map.of("message",
				"Variants retrieved successfully", "data", variants));
	}

	/**
	 * Creates a new variant for an existing product. (Admin only) POST
	 * /api/variants/create/{productId}
	 */
	@PostMapping("/create/{productId}")
	@PreAuthorize("hasRole('ADMIN')") // 💡 Method-level security
	public ResponseEntity<?> createVariant(@PathVariable Long productId,
			@RequestBody ProductVariantDTO dto) {

		// Fetch the Product entity to link the variant to
		Product product = productService.getProductEntityById(productId)
				.orElseThrow(() -> new RuntimeException(
						"Product not found with ID: " + productId));

		ProductVariant variant = variantService.createVariant(dto, product);

		return ResponseEntity.ok(Map.of("message",
				"Variant created successfully", "data", variant));
	}

	/**
	 * Updates an existing variant's details (Admin only). PUT
	 * /api/variants/{variantId}
	 */
	@PutMapping("/{variantId}")
	@PreAuthorize("hasRole('ADMIN')") // 💡 Method-level security
	public ResponseEntity<?> updateVariant(@PathVariable Long variantId,
			@RequestBody ProductVariantDTO dto) {
		ProductVariant updated = variantService.updateVariant(variantId, dto);
		return ResponseEntity.ok(Map.of("message",
				"Variant updated successfully", "data", updated));
	}

	/**
	 * Deletes a specific product variant (Admin only). DELETE
	 * /api/variants/{variantId}
	 */
	@DeleteMapping("/{variantId}")
	@PreAuthorize("hasRole('ADMIN')") // 💡 Method-level security
	public ResponseEntity<?> deleteVariant(@PathVariable Long variantId) {
		variantService.deleteVariant(variantId);
		return ResponseEntity
				.ok(Map.of("message", "Variant deleted successfully"));
	}
}
