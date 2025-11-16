package in.ns.main.service;

import in.ns.main.entity.Cart;

public interface CartService {
	Cart getCartByUsername(String username);
	Cart addItemToCart(String username, Long productId, Long variantId,
			int quantity);
	Cart removeItemFromCart(String username, Long productId);
	void clearCart(String username);
}
