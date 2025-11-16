package in.ns.main.impl;

import java.util.ArrayList;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import in.ns.main.entity.Cart;
import in.ns.main.entity.CartItem;
import in.ns.main.entity.Product;
import in.ns.main.entity.ProductVariant;
import in.ns.main.entity.User;
import in.ns.main.repository.CartItemRepository;
import in.ns.main.repository.CartRepository;
import in.ns.main.repository.ProductRepository;
import in.ns.main.repository.ProductVariantRepository;
import in.ns.main.repository.UserRepository;
import in.ns.main.service.CartService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

	private final CartRepository cartRepository;
	private final CartItemRepository cartItemRepository;
	private final UserRepository userRepository;
	private final ProductRepository productRepository;
	private final ProductVariantRepository productVariantRepository;

	@Override
	public Cart getCartByUsername(String username) {
		User user = userRepository.findByEmail(username).orElseThrow(
				() -> new RuntimeException("User not found: " + username));

		return cartRepository.findByUser(user).orElseGet(() -> {
			Cart cart = Cart.builder().user(user).items(new ArrayList<>())
					.build();
			return cartRepository.save(cart);
		});
	}

	@Override
	@Transactional
	public Cart addItemToCart(String username, Long productId, Long variantId,
			int quantity) {
		Cart cart = getCartByUsername(username);
		Product product = productRepository.findById(productId)
				.orElseThrow(() -> new RuntimeException("Product not found"));

		ProductVariant variant = null;
		Integer availableStock = product.getStock(); // Start with base product
														// stock

		if (variantId != null) {
			// 💡 NEW LOGIC: Find the variant and update stock
			variant = productVariantRepository.findById(variantId).orElseThrow(
					() -> new RuntimeException("Product Variant not found"));

			// Ensure the variant belongs to the product (important validation)
			if (!variant.getProduct().getId().equals(productId)) {
				throw new RuntimeException(
						"Product Variant does not belong to the Product ID provided.");
			}

			availableStock = variant.getStock(); // Use variant's stock for
													// validation
		}

		// 💡 OLD LOGIC WAS: findByCartAndProduct. Now must include variant!
		// Since variant can be null, we need a new or more flexible repository
		// method.
		// For simplicity, we'll try to find by product and variant.

		// You must add this method to CartItemRepository:
		// Optional<CartItem> findByCartAndProductAndVariant(Cart cart, Product
		// product, ProductVariant variant);

		CartItem existingItem = cartItemRepository
				.findByCartAndProductAndVariant(cart, product, variant) // 💡
																		// FIX
																		// 1:
																		// Check
																		// for
																		// existing
																		// item
																		// with
																		// this
																		// variant
				.orElse(CartItem.builder().cart(cart).product(product)
						.variant(variant) // 💡 FIX 2: Set the variant on the
											// CartItem
						.quantity(0).build());

		int currentQuantity = existingItem.getQuantity();
		int newTotalQuantity = currentQuantity + quantity;

		// 💡 FIX 3: Check for sufficient stock (using variant stock if
		// available)
		if (newTotalQuantity > availableStock) {
			throw new RuntimeException(
					"Insufficient stock. Only " + availableStock
							+ " units available for " + product.getName()
							+ (variant != null
									? " (" + variant.getSize() + "/"
											+ variant.getColor() + ")"
									: ""));
		}

		existingItem.setQuantity(newTotalQuantity);

		// If you want to store the item's price at the time of addition
		// (recommended)
		// existingItem.setPrice(variant != null ? variant.getPrice() :
		// product.getPrice());

		cartItemRepository.save(existingItem);

		if (!cart.getItems().contains(existingItem)) {
			cart.getItems().add(existingItem);
		}

		return cartRepository.save(cart);
	}
	@Override
	@Transactional
	public Cart removeItemFromCart(String username, Long productId) {
		Cart cart = getCartByUsername(username);
		Product product = productRepository.findById(productId)
				.orElseThrow(() -> new RuntimeException("Product not found"));

		CartItem item = cartItemRepository.findByCartAndProduct(cart, product)
				.orElseThrow(() -> new RuntimeException("Product not in cart"));

		cart.getItems().remove(item);
		cartItemRepository.delete(item);

		return cartRepository.save(cart);
	}

	@Override
	@Transactional
	public void clearCart(String username) {
		Cart cart = getCartByUsername(username);
		cartItemRepository.deleteAll(cart.getItems());
		cart.getItems().clear();
		cartRepository.save(cart);
	}
}