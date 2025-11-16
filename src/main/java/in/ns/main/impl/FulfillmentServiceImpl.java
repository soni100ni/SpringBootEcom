package in.ns.main.impl;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Random;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import in.ns.main.entity.Address;
import in.ns.main.entity.Warehouse;
import in.ns.main.entity.WarehouseInventory;
import in.ns.main.repository.WarehouseInventoryRepository;
import in.ns.main.repository.WarehouseRepository;
import in.ns.main.service.FulfillmentService;
import in.ns.main.utils.GeoUtils;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FulfillmentServiceImpl implements FulfillmentService {

	private final WarehouseRepository warehouseRepo;
	private final WarehouseInventoryRepository inventoryRepo;

	@Override
	public Warehouse findNearestWarehouse(Long productId, Address address) {
		List<WarehouseInventory> inventories = inventoryRepo
				.findByProductId(productId);
		Warehouse nearest = null;
		double bestDistance = Double.MAX_VALUE;

		for (WarehouseInventory inv : inventories) {
			if (inv.getQuantity() <= 0)
				continue;

			Warehouse w = inv.getWarehouse();
			if (w.getServiceablePincodes() != null && !w
					.getServiceablePincodes().contains(address.getPincode()))
				continue;

			double dist = GeoUtils.distance(address.getLatitude(),
					address.getLongitude(), w.getLatitude(), w.getLongitude());

			if (dist < bestDistance) {
				bestDistance = dist;
				nearest = w;
			}
		}

		if (nearest == null) {
			throw new RuntimeException(
					"❌ No warehouse available for this address");
		}

		return nearest;
	}

	@Override
	public LocalDate calculateEddForDistance(double distanceKm) {
		int transitDays = (int) Math.ceil(distanceKm / 500.0);
		return LocalDate.now().plusDays(transitDays + 1L);
	}

	// ✅ Mock tracking info (you can later connect this with Shiprocket,
	// Delhivery, etc.)
	@Override
	public ResponseEntity<?> getTrackingDetails(Long orderId) {
		// Example mock data
		Random random = new Random();
		String trackingId = "TRK" + (100000 + random.nextInt(900000));
		String status = "In Transit";
		String courier = "Delhivery";
		LocalDate estimatedDelivery = LocalDate.now().plusDays(3);

		return ResponseEntity.ok(Map.of("orderId", orderId, "trackingId",
				trackingId, "courier", courier, "status", status, "lastUpdated",
				LocalDate.now(), "estimatedDeliveryDate", estimatedDelivery));
	}
}
