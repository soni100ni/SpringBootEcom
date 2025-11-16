// File: in/ns/main/repository/OrderTimelineRepository.java
package in.ns.main.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import in.ns.main.entity.Order; // Import the Order entity for the custom method
import in.ns.main.entity.OrderTimeline; // Import the OrderTimeline entity

/**
 * Repository interface for managing OrderTimeline entities. Extends
 * JpaRepository to provide standard database operations and includes a custom
 * method to fetch the timeline for an order.
 */
@Repository
public interface OrderTimelineRepository
		extends
			JpaRepository<OrderTimeline, Long> {

	/**
	 * Retrieves all timeline entries for a specific Order, ordered ascending by
	 * timestamp (the oldest event first). * This method uses Spring Data JPA's
	 * Query Derivation mechanism.
	 */
	List<OrderTimeline> findByOrderOrderByTimestampAsc(Order order);
}