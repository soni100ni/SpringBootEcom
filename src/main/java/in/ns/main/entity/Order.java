// File: Order.java
package in.ns.main.entity;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column; // Import new dependency
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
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
@Table(name = "orders")
public class Order {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@ManyToOne
	@JsonIgnore
	private User user;
	private BigDecimal totalAmount;

	// --- NEW FIELDS ADDED HERE ---
	@Column(unique = true) // Ensure Tracking ID is unique
	private String trackingId;
	private LocalDateTime estimatedDeliveryDate;
	private String shippingMethod; // e.g., "Standard", "Express"
	// -----------------------------

	@Enumerated(EnumType.STRING)
	private ProductStatus status;
	@Enumerated(EnumType.STRING)
	private PaymentMethodType paymentMethod;
	private String stripePaymentIntentId;
	private LocalDateTime createdAt;
	@OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<OrderItem> items;

	@ManyToOne
	private Warehouse warehouse;

}