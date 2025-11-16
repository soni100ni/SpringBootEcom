// File: in/ns/main/repository/ReturnRequestRepository.java
package in.ns.main.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import in.ns.main.entity.ReturnRequest; // Import the ReturnRequest entity

/**
 * Repository interface for managing ReturnRequest entities. Extends
 * JpaRepository to provide standard database operations.
 */
@Repository
public interface ReturnRequestRepository
		extends
			JpaRepository<ReturnRequest, Long> {
	// Standard methods like save(), findById(), findAll(), etc., are
	// automatically available.

	// Optional: Add custom query methods here if needed,
	// e.g., ReturnRequest findByOrderId(Long orderId);
}