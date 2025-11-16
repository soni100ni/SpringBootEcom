// File: OrderTimeline.java
package in.ns.main.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "order_timeline")
public class OrderTimeline {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne // Link back to the Order
	private Order order;

	@Enumerated(EnumType.STRING)
	private ProductStatus status; // The status at this point in time

	private LocalDateTime timestamp; // When the status was set

	private String notes; // Optional: e.g., "Handed off to FedEx"

	// Auto-set the timestamp before persisting
	// You would add a @PrePersist method or set this in your service layer
	// Example: private LocalDateTime timestamp = LocalDateTime.now();
}