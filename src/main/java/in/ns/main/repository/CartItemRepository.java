package in.ns.main.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import in.ns.main.entity.Cart;
import in.ns.main.entity.CartItem;
import in.ns.main.entity.Product;
import in.ns.main.entity.ProductVariant;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {

	// Find a specific cart item by cart and product
	Optional<CartItem> findByCartAndProduct(Cart cart, Product product);
	Optional<CartItem> findByCartAndProductAndVariant(Cart cart,
			Product product, ProductVariant variant);
}
