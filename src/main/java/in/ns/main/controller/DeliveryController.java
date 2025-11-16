package in.ns.main.controller;

import java.time.LocalDate;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import in.ns.main.entity.Address;
import in.ns.main.entity.Warehouse;
import in.ns.main.repository.AddressRepository;
import in.ns.main.service.FulfillmentService;
import in.ns.main.utils.GeoUtils;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/delivery")
@RequiredArgsConstructor
public class DeliveryController {

	private final FulfillmentService fulfillmentService;
	private final AddressRepository addressRepo;

	@GetMapping("/check")
	public ResponseEntity<?> checkDelivery(@RequestParam Long productId,
			@RequestParam Long addressId) {

		Address address = addressRepo.findById(addressId)
				.orElseThrow(() -> new RuntimeException("Address not found"));

		Warehouse warehouse = fulfillmentService.findNearestWarehouse(productId,
				address);

		double distance = GeoUtils.distance(address.getLatitude(),
				address.getLongitude(), warehouse.getLatitude(),
				warehouse.getLongitude());
		int transitDays = (int) Math.ceil(distance / 500.0);
		LocalDate edd = LocalDate.now().plusDays(transitDays + 1);

		return ResponseEntity.ok(Map.of("warehouse", warehouse.getName(),
				"distanceKm", distance, "estimatedDeliveryDate", edd));
	}
	@GetMapping("/track/{orderId}")
	public ResponseEntity<?> trackOrder(@PathVariable Long orderId) {
		return fulfillmentService.getTrackingDetails(orderId);
	}

}
