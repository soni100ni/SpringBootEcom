package in.ns.main.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import in.ns.main.entity.ShipmentTracking;

public interface ShipmentTrackingRepository
		extends
			JpaRepository<ShipmentTracking, Long> {
	Optional<ShipmentTracking> findByTrackingId(String trackingId);
	Optional<ShipmentTracking> findByOrder_Id(Long orderId);
}
