package in.ns.main.service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import in.ns.main.entity.Order;
import in.ns.main.entity.ShipmentTracking;
import in.ns.main.repository.OrderRepository;
import in.ns.main.repository.ShipmentTrackingRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ShipmentTrackingService {

	private final ShipmentTrackingRepository trackingRepository;
	private final OrderRepository orderRepository;
	private final RestTemplate restTemplate = new RestTemplate(); // replace
																	// with
																	// WebClient
																	// if you
																	// prefer

	/**
	 * Create new tracking (call this after booking shipment with courier)
	 */
	public ShipmentTracking createTracking(Long orderId, String courierName,
			String trackingId) {
		Order order = orderRepository.findById(orderId)
				.orElseThrow(() -> new RuntimeException("Order not found"));

		ShipmentTracking t = ShipmentTracking.builder().order(order)
				.courierName(courierName).trackingId(trackingId)
				.currentStatus("CREATED").lastLocation("WAREHOUSE")
				.lastUpdated(LocalDateTime.now()).build();

		return trackingRepository.save(t);
	}

	/**
	 * Update tracking status (used by webhook)
	 */
	public ShipmentTracking updateStatus(String trackingId, String status,
			String location) {
		ShipmentTracking tracking = trackingRepository
				.findByTrackingId(trackingId)
				.orElseThrow(() -> new RuntimeException("Tracking not found"));

		tracking.setCurrentStatus(status);
		tracking.setLastLocation(location);
		tracking.setLastUpdated(LocalDateTime.now());
		return trackingRepository.save(tracking);
	}

	/**
	 * Fetch latest tracking info from external courier (mocked). Replace with
	 * real API.
	 */
	public Map<String, Object> fetchFromCourier(String trackingId) {
		// Example: call courier API and return JSON map
		// Map response =
		// restTemplate.getForObject("https://api.courier.com/track/" +
		// trackingId, Map.class);
		// return response;

		// Mock response for now:
		return Map.of("trackingId", trackingId, "status", "IN_TRANSIT",
				"lastLocation", "Courier Hub", "lastUpdated",
				LocalDateTime.now().toString());
	}

	public Optional<ShipmentTracking> getByOrderId(Long orderId) {
		return trackingRepository.findByOrder_Id(orderId);
	}
}
