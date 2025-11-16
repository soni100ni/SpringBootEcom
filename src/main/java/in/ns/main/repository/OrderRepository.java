package in.ns.main.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import in.ns.main.entity.Order;
import in.ns.main.entity.User;

public interface OrderRepository extends JpaRepository<Order, Long> {
	List<Order> findByUser(User user);
}
