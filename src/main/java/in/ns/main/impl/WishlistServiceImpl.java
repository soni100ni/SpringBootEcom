package in.ns.main.impl;

import java.util.ArrayList;

import org.springframework.stereotype.Service;

import in.ns.main.entity.Product;
import in.ns.main.entity.User;
import in.ns.main.entity.Wishlist;
import in.ns.main.repository.ProductRepository;
import in.ns.main.repository.WishlistRepository;
import in.ns.main.service.WishlistService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class WishlistServiceImpl implements WishlistService {

	private final WishlistRepository wishlistRepository;
	private final ProductRepository productRepository;

	@Override
	public Wishlist addProductToWishlist(User user, Product product) {
		Wishlist wishlist = wishlistRepository.findByUser(user).orElse(Wishlist
				.builder().user(user).products(new ArrayList<>()).build());

		if (!wishlist.getProducts().contains(product)) {
			wishlist.getProducts().add(product);
		}

		return wishlistRepository.save(wishlist);
	}

	@Override
	public Wishlist getWishlist(User user) {
		return wishlistRepository.findByUser(user).orElse(Wishlist.builder()
				.user(user).products(new ArrayList<>()).build());
	}

	@Override
	public void removeProductFromWishlist(User user, Long productId) {
		Wishlist wishlist = wishlistRepository.findByUser(user)
				.orElseThrow(() -> new RuntimeException("Wishlist not found"));

		wishlist.getProducts().removeIf(p -> p.getId().equals(productId));
		wishlistRepository.save(wishlist);
	}
}
