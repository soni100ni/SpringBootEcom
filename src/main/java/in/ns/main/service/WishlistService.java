package in.ns.main.service;

import in.ns.main.entity.Product;
import in.ns.main.entity.User;
import in.ns.main.entity.Wishlist;

public interface WishlistService {
	Wishlist addProductToWishlist(User user, Product product);
	Wishlist getWishlist(User user);
	void removeProductFromWishlist(User user, Long productId);
}
