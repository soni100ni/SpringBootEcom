package in.ns.main.controller;

import java.util.Map; // 💡 NEW IMPORT

import org.springframework.http.HttpStatus; // 💡 NEW IMPORT
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
// ... other imports ...
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import in.ns.main.entity.Cart;
import in.ns.main.service.CartService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

	private final CartService cartService;

	@GetMapping
	public ResponseEntity<?> getCart(
			@AuthenticationPrincipal UserDetails user) {
		if (user == null) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
					Map.of("message", "Authentication required to view cart."));
		}

		try {
			Cart cart = cartService.getCartByUsername(user.getUsername());

			if (cart == null) {
				return ResponseEntity.status(HttpStatus.NOT_FOUND)
						.body(Map.of("message", "Cart not found"));
			}

			// 💡 If cart exists but has no items
			if (cart.getItems() == null || cart.getItems().isEmpty()) {
				return ResponseEntity.ok(Map.of("message",
						"No items found in cart", "data", Map.of("id",
								cart.getId(), "items", java.util.List.of())));
			}

			// 💡 If cart has items
			return ResponseEntity.ok(Map.of("message",
					"Cart retrieved successfully", "data", cart));

		} catch (RuntimeException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(Map.of("message", e.getMessage()));
		}
	}

	@PostMapping("/add")
	public ResponseEntity<?> addToCart(
			@AuthenticationPrincipal UserDetails user,
			@RequestParam Long productId,
			@RequestParam(required = false) Long variantId, // 💡 FIX 1: Accept
															// optional
															// variantId
			@RequestParam int quantity) {

		if (quantity <= 0) { // 💡 Input validation
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
					Map.of("message", "Quantity must be greater than zero."));
		}

		try {
			// 💡 FIX 2: Pass variantId to the service method
			Cart cart = cartService.addItemToCart(user.getUsername(), productId,
					variantId, quantity);

			return ResponseEntity.ok(Map.of("message",
					"Item added to cart successfully", "data", cart));
		} catch (RuntimeException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body(Map.of("message", e.getMessage()));
		}
	}

	@PostMapping("/remove")
	public ResponseEntity<?> removeFromCart( // 💡 Changed return type
			@AuthenticationPrincipal UserDetails user,
			@RequestParam Long productId) {
		try {
			Cart cart = cartService.removeItemFromCart(user.getUsername(),
					productId);
			// 💡 Returns structured response
			return ResponseEntity.ok(Map.of("message",
					"Item removed from cart successfully", "data", cart));
		} catch (RuntimeException e) {
			// 💡 Handles Product not in cart or Product not found exceptions
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body(Map.of("message", e.getMessage()));
		}
	}
}