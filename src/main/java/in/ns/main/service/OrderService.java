// File: in/ns/main/service/OrderService.java
package in.ns.main.service;

import java.util.List;

import in.ns.main.entity.Order;
import in.ns.main.entity.OrderTimeline; // 👈 NEW IMPORT
import in.ns.main.entity.ReturnRequest; // 👈 NEW IMPORT

public interface OrderService {
	Order createOrderByUsername(String email);
	List<Order> getOrdersByUsername(String email);
	Order getOrderById(Long orderId);
	List<Order> getAllOrders();
	Order updateOrderStatus(Long orderId, String status);

	// --- NEW METHODS FOR TRACKING & EDD LOGIC ---
	Order calculateAndSetEDD(Long orderId, String shippingMethod,
			int transitDays);
	Order generateAndSetTrackingId(Long orderId);

	/**
	 * Retrieves the chronological tracking timeline for an order. The return
	 * type MUST be List<OrderTimeline> to match the implementation.
	 */
	List<OrderTimeline> getOrderTimeline(Long orderId); // 👈 CORRECTED RETURN
														// TYPE

	// --- NEW METHODS FOR RETURN/REFUND ENDPOINTS ---
	ReturnRequest createReturnRequest(Long orderId, String reason,
			String resolutionType);
	ReturnRequest updateReturnRequestStatus(Long requestId, String newStatus,
			String adminNotes);
}