package in.ns.main.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import in.ns.main.entity.Product;
import in.ns.main.entity.User;
import in.ns.main.entity.Wishlist;
import in.ns.main.repository.ProductRepository;
import in.ns.main.repository.UserRepository;
import in.ns.main.service.WishlistService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/wishlist")
@RequiredArgsConstructor
public class WishlistController {

	private final WishlistService wishlistService;
	private final ProductRepository productRepository;
	private final UserRepository userRepository;

	private User getCurrentUser(UserDetails userDetails) {
		return userRepository.findByEmail(userDetails.getUsername())
				.orElseThrow(
						() -> new RuntimeException("User not found with email: "
								+ userDetails.getUsername()));
	}

	@PostMapping("/add/{productId}")
	public ResponseEntity<?> addToWishlist(
			@AuthenticationPrincipal UserDetails userDetails,
			@PathVariable Long productId) {

		User user = getCurrentUser(userDetails);
		Product product = productRepository.findById(productId)
				.orElseThrow(() -> new RuntimeException(
						"Product not found with ID: " + productId));

		Wishlist wishlist = wishlistService.addProductToWishlist(user, product);
		return ResponseEntity.ok(wishlist);
	}

	@GetMapping
	public ResponseEntity<?> getWishlist(
			@AuthenticationPrincipal UserDetails userDetails) {
		User user = getCurrentUser(userDetails);
		Wishlist wishlist = wishlistService.getWishlist(user);

		// Check if wishlist is null or empty
		if (wishlist == null || wishlist.getProducts() == null
				|| wishlist.getProducts().isEmpty()) {
			return ResponseEntity
					.ok(Map.of("message", "No products found in wishlist"));
		}

		return ResponseEntity.ok(wishlist);
	}

	@DeleteMapping("/{productId}")
	public ResponseEntity<?> removeFromWishlist(
			@AuthenticationPrincipal UserDetails userDetails,
			@PathVariable Long productId) {

		User user = getCurrentUser(userDetails);
		wishlistService.removeProductFromWishlist(user, productId);
		return ResponseEntity
				.ok(Map.of("message", "Product removed from wishlist"));
	}
}
