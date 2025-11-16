package in.ns.main.service;

import org.springframework.http.ResponseEntity;

import in.ns.main.entity.Address;
import in.ns.main.entity.Warehouse;

public interface FulfillmentService {

	// Finds the nearest warehouse for a given product and delivery address
	Warehouse findNearestWarehouse(Long productId, Address address);

	// Calculates estimated delivery date based on distance
	java.time.LocalDate calculateEddForDistance(double distanceKm);

	ResponseEntity<?> getTrackingDetails(Long orderId);

}
