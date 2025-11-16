package in.ns.main.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import in.ns.main.entity.User;
import in.ns.main.entity.Wishlist;

public interface WishlistRepository extends JpaRepository<Wishlist, Long> {
	Optional<Wishlist> findByUser(User user);
}
