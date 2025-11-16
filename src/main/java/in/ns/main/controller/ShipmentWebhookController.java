package in.ns.main.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import in.ns.main.service.ShipmentTrackingService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/webhooks/shipment")
@RequiredArgsConstructor
public class ShipmentWebhookController {

	private final ShipmentTrackingService trackingService;

	/**
	 * Couriers will POST updates to this endpoint. Example payload
	 * (courier-dependent): { "trackingId": "SR12345", "status":
	 * "OUT_FOR_DELIVERY", "location": "Mumbai Hub" }
	 */
	@PostMapping
	public ResponseEntity<?> receiveUpdate(
			@RequestBody Map<String, Object> payload,
			@RequestHeader(value = "X-Signature", required = false) String signature) {
		// Optional: verify signature/header from courier (recommended in prod)
		String trackingId = (String) payload.get("trackingId");
		String status = (String) payload.get("status");
		String location = payload.getOrDefault("location", "").toString();

		trackingService.updateStatus(trackingId, status, location);
		return ResponseEntity.ok(Map.of("message", "ok"));
	}
}
