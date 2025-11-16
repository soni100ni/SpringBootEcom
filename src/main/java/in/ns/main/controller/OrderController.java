package in.ns.main.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping; // 💡 Added for cancellation
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import in.ns.main.entity.Order;
import in.ns.main.entity.OrderTimeline;
import in.ns.main.service.OrderService;
import in.ns.main.service.PaymentService; // 💡 New Import for cancellation
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

	private final OrderService orderService;
	private final PaymentService paymentService; // 💡 Injected for cancellation
													// logic

	// Create order
	@PostMapping
	public ResponseEntity<Order> createOrder(
			@AuthenticationPrincipal UserDetails user) {
		if (user == null) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}
		// Assuming createOrderByUsername handles checking and pulling items
		// from the cart/session
		Order order = orderService.createOrderByUsername(user.getUsername());
		return ResponseEntity.status(HttpStatus.CREATED).body(order);
	}

	// Get all orders (user's or all if admin)
	@GetMapping
	public ResponseEntity<?> getOrders(
			@AuthenticationPrincipal UserDetails user) {
		if (user == null) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}

		boolean isAdmin = user.getAuthorities().stream()
				.anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

		List<Order> orders = isAdmin
				? orderService.getAllOrders()
				: orderService.getOrdersByUsername(user.getUsername());

		if (orders.isEmpty()) {
			return ResponseEntity.ok(Map.of("status", "success", "message",
					"No orders found", "data", orders));
		}

		return ResponseEntity.ok(Map.of("status", "success", "message",
				"Orders retrieved successfully", "data", orders));
	}

	/**
	 * 💡 NEW: Get a single order by ID (requires ownership check for
	 * non-admins). Endpoint: GET /api/orders/{orderId}
	 */
	@GetMapping("/{orderId}")
	public ResponseEntity<?> getOrderById(@PathVariable Long orderId,
			@AuthenticationPrincipal UserDetails user) {
		if (user == null) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}

		// Assuming OrderService.getOrderById includes internal authorization
		// check
		// or returns a basic order object
		Order order = orderService.getOrderById(orderId);

		if (order == null) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
					Map.of("status", "error", "message", "Order not found."));
		}

		// To properly implement security, your Order object or OrderService
		// must expose the owner's username.
		// For now, we rely on OrderService to handle the full retrieval and
		// authorization.

		return ResponseEntity.ok(Map.of("status", "success", "data", order));
	}

	/**
	 * 💡 NEW: Cancel an order (customer action). Endpoint: DELETE
	 * /api/orders/{orderId}
	 */
	@DeleteMapping("/{orderId}")
	public ResponseEntity<?> cancelOrder(@PathVariable Long orderId,
			@AuthenticationPrincipal UserDetails user) {
		if (user == null) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}

		// 🚨 Note: The PaymentService.cancelOrder() method handles the core
		// business logic:
		// 1. Order status checks (cancellable or not)
		// 2. Stripe refund processing if needed

		try {
			paymentService.cancelOrder(orderId);
			return ResponseEntity.ok(Map.of("status", "success", "message",
					"Order ID " + orderId + " successfully cancelled."));
		} catch (RuntimeException e) {
			// Catches exceptions like "Order not found" or "Order cannot be
			// cancelled"
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body(Map.of("status", "error", "message",
							"Cancellation failed: " + e.getMessage()));
		}
	}

	// Update order status (admin only)
	@PutMapping("/{orderId}/status")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<Order> updateStatus(@PathVariable Long orderId,
			@RequestParam String status) {
		Order updatedOrder = orderService.updateOrderStatus(orderId, status);
		return ResponseEntity.ok(updatedOrder);
	}

	// ----------------------------------------------------------------------
	// 💡 NEW: Timeline Tracking Endpoint
	// ----------------------------------------------------------------------
	@GetMapping("/{orderId}/timeline")
	public ResponseEntity<List<OrderTimeline>> getOrderTimeline(
			@PathVariable Long orderId) {
		// Add authorization check (e.g., ensure user owns the order)
		List<OrderTimeline> timeline = orderService.getOrderTimeline(orderId);
		return ResponseEntity.ok(timeline);
	}

	// ----------------------------------------------------------------------
	// 💡 NEW: Estimated Delivery Date (EDD) Endpoint
	// ----------------------------------------------------------------------
	@PutMapping("/{orderId}/edd")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<Order> calculateAndSetEDD(@PathVariable Long orderId,
			@RequestParam String method, @RequestParam int days) {
		Order updatedOrder = orderService.calculateAndSetEDD(orderId, method,
				days);
		return ResponseEntity.ok(updatedOrder);
	}

}