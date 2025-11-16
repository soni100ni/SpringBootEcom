package in.ns.main.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "shipment_tracking")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShipmentTracking {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(unique = true, nullable = false)
	private String trackingId; // courier tracking id

	private String courierName; // e.g., "Shiprocket"

	private String currentStatus; // e.g., "IN_TRANSIT", "OUT_FOR_DELIVERY"

	private String lastLocation;

	private LocalDateTime lastUpdated;

	@OneToOne
	@JoinColumn(name = "order_id", unique = true)
	private in.ns.main.entity.Order order;
}
