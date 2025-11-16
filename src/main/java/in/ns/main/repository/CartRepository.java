package in.ns.main.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import in.ns.main.entity.Cart;
import in.ns.main.entity.User;

public interface CartRepository extends JpaRepository<Cart, Long> {
	Optional<Cart> findByUser(User user);
}