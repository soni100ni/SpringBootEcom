// File: in/ns/main/controller/ReturnController.java
package in.ns.main.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import in.ns.main.dto.ReturnRequestDto;
import in.ns.main.entity.ReturnRequest;
import in.ns.main.service.OrderService;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/returns")
public class ReturnController {

	private final OrderService orderService;

	// -----------------------------------------------------------------
	// Customer Endpoint: Initiate Return Request
	// -----------------------------------------------------------------

	/**
	 * Customer initiates a return request for a delivered order. Endpoint: POST
	 * /api/returns
	 */
	@PostMapping
	public ResponseEntity<ReturnRequest> createReturnRequest(
			@RequestBody ReturnRequestDto requestDto) {
		// NOTE: Authentication and ownership check should be performed here
		// before calling the service layer.

		ReturnRequest newRequest = orderService.createReturnRequest(
				requestDto.getOrderId(), requestDto.getReason(),
				requestDto.getResolutionType());
		return new ResponseEntity<>(newRequest, HttpStatus.CREATED);
	}

	// -----------------------------------------------------------------
	// Admin Endpoint: Manage Return/Refund Status
	// -----------------------------------------------------------------

	/**
	 * Admin/Internal system approves, denies, or refunds a request. Endpoint:
	 * PUT /api/returns/{requestId}/status?newStatus=APPROVED&notes=RMA-1234
	 */
	@PutMapping("/{requestId}/status")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<ReturnRequest> updateReturnRequestStatus(
			@PathVariable Long requestId, @RequestParam String newStatus,
			@RequestParam(required = false) String notes) {

		ReturnRequest updatedRequest = orderService
				.updateReturnRequestStatus(requestId, newStatus, notes);

		return ResponseEntity.ok(updatedRequest);
	}
}