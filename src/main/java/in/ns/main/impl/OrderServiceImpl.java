package in.ns.main.impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import in.ns.main.entity.Cart;
import in.ns.main.entity.CartItem;
import in.ns.main.entity.Order;
import in.ns.main.entity.OrderItem;
import in.ns.main.entity.OrderTimeline;
import in.ns.main.entity.Product;
import in.ns.main.entity.ProductStatus;
import in.ns.main.entity.ProductVariant;
import in.ns.main.entity.ReturnRequest;
import in.ns.main.entity.ReturnStatus; // 💡 NEW IMPORT
import in.ns.main.entity.User;
import in.ns.main.repository.CartItemRepository;
import in.ns.main.repository.CartRepository;
import in.ns.main.repository.OrderRepository;
import in.ns.main.repository.OrderTimelineRepository;
import in.ns.main.repository.ProductRepository;
import in.ns.main.repository.ReturnRequestRepository;
import in.ns.main.repository.UserRepository;
import in.ns.main.service.OrderService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

	private final OrderRepository orderRepository;
	private final CartRepository cartRepository;
	private final CartItemRepository cartItemRepository;
	private final ProductRepository productRepository;
	private final UserRepository userRepository;

	// NEW DEPENDENCIES for Timeline and Returns
	private final OrderTimelineRepository orderTimelineRepository;
	private final ReturnRequestRepository returnRequestRepository;
	// END NEW DEPENDENCIES

	// ----------------------------------------------------------------------
	// --- Existing Methods ---
	// ----------------------------------------------------------------------

	@Override
	@Transactional
	public Order createOrderByUsername(String email) {
		User user = userRepository.findByEmail(email).orElseThrow(
				() -> new RuntimeException("User not found: " + email));

		Cart cart = cartRepository.findByUser(user)
				.orElseThrow(() -> new RuntimeException(
						"Cart not found for user: " + email));

		if (cart.getItems().isEmpty()) {
			throw new RuntimeException("Cart is empty");
		}

		List<OrderItem> orderItems = new ArrayList<>();
		BigDecimal totalAmount = BigDecimal.ZERO;

		// ... (Stock check and deduction logic remains the same) ...
		for (CartItem cartItem : cart.getItems()) {
			Product product = cartItem.getProduct();
			ProductVariant variant = cartItem.getVariant();
			int quantity = cartItem.getQuantity();
			BigDecimal price;
			int stock;

			if (variant != null) {
				price = variant.getPrice();
				stock = variant.getStock();
				if (stock < quantity)
					throw new RuntimeException(
							"Insufficient stock for variant of "
									+ product.getName());
				variant.setStock(stock - quantity);
			} else {
				price = product.getPrice();
				stock = product.getStock();
				if (stock < quantity)
					throw new RuntimeException("Insufficient stock for product "
							+ product.getName());
				product.setStock(stock - quantity);
			}

			OrderItem orderItem = OrderItem.builder().product(product)
					.variant(variant).quantity(quantity).price(price).build();
			orderItems.add(orderItem);
			totalAmount = totalAmount
					.add(price.multiply(BigDecimal.valueOf(quantity)));
		}

		Order order = Order.builder().user(user).items(orderItems)
				.totalAmount(totalAmount).status(ProductStatus.PENDING_PAYMENT)
				.createdAt(LocalDateTime.now()).build();

		orderItems.forEach(item -> item.setOrder(order));

		Order savedOrder = orderRepository.save(order);

		// TIMELINE TRACKING: Log initial status
		logOrderStatusChange(savedOrder, ProductStatus.PENDING_PAYMENT,
				"Order placed successfully.");

		// Clear cart
		cartItemRepository.deleteAll(cart.getItems());
		cart.getItems().clear();
		cartRepository.save(cart);

		return savedOrder;
	}

	@Override
	public List<Order> getOrdersByUsername(String email) {
		User user = userRepository.findByEmail(email).orElseThrow(
				() -> new RuntimeException("User not found: " + email));
		return orderRepository.findByUser(user);
	}

	@Override
	public List<Order> getAllOrders() {
		return orderRepository.findAll();
	}

	@Override
	public Order getOrderById(Long orderId) {
		return orderRepository.findById(orderId)
				.orElseThrow(() -> new RuntimeException(
						"Order not found with ID: " + orderId));
	}

	// ----------------------------------------------------------------------
	// --- Feature Implementations ---
	// ----------------------------------------------------------------------

	// 1. TIMELINE TRACKING & TRACKING ID GENERATION
	@Override
	@Transactional
	public Order updateOrderStatus(Long orderId, String status) {

		ProductStatus newStatus = ProductStatus.fromString(status);

		if (newStatus == null) {
			throw new IllegalArgumentException(
					"Invalid order status provided: " + status);
		}

		Order order = getOrderById(orderId);

		// TRACKING ID GENERATION: Generate ID when status moves to SHIPPED
		if (newStatus == ProductStatus.SHIPPED
				&& order.getTrackingId() == null) {

			String trackingId = "NS-" + UUID.randomUUID().toString()
					.substring(0, 8).toUpperCase();
			order.setTrackingId(trackingId);

			// If EDD wasn't calculated earlier (e.g., during payment
			// confirmation), calculate a default now
			if (order.getEstimatedDeliveryDate() == null) {
				// Default calculation if a specific method wasn't chosen/saved
				calculateAndSetEDD(orderId, "Standard", 5);
			}
		}

		// Update the main Order status
		order.setStatus(newStatus);

		// TIMELINE TRACKING: Log the change
		logOrderStatusChange(order, newStatus, null);

		return orderRepository.save(order);
	}

	// Helper method for Timeline Logging
	private void logOrderStatusChange(Order order, ProductStatus status,
			String notes) {
		OrderTimeline timelineEntry = OrderTimeline.builder().order(order)
				.status(status).timestamp(LocalDateTime.now()).notes(notes)
				.build();
		orderTimelineRepository.save(timelineEntry);
	}

	// 2. ESTIMATED DELIVERY DATE (EDD) LOGIC
	@Override
	@Transactional
	public Order calculateAndSetEDD(Long orderId, String shippingMethod,
			int transitDays) {
		Order order = getOrderById(orderId);

		// EDD CALCULATION: Order Creation Time + 2 Days Processing + Transit
		// Days
		LocalDateTime estimatedDate = order.getCreatedAt().plusDays(2) // Assumed
				.plusDays(transitDays);

		order.setShippingMethod(shippingMethod);
		order.setEstimatedDeliveryDate(estimatedDate);

		return orderRepository.save(order);
	}

	@Override // Explicitly defined method for tracking ID
	@Transactional
	public Order generateAndSetTrackingId(Long orderId) {
		Order order = getOrderById(orderId);

		if (order.getTrackingId() != null) {
			throw new IllegalStateException("Order already has a tracking ID.");
		}

		String trackingId = "NS-"
				+ UUID.randomUUID().toString().substring(0, 8).toUpperCase();
		order.setTrackingId(trackingId);

		return orderRepository.save(order);
	}

	// 3. RETURN/REFUND ENDPOINTS
	@Override
	@Transactional
	public ReturnRequest createReturnRequest(Long orderId, String reason,
			String resolutionType) {
		Order order = getOrderById(orderId);

		// Business Rule: Check if the order is eligible for return
		if (order.getStatus() != ProductStatus.DELIVERED) {
			throw new IllegalStateException(
					"Return can only be requested for DELIVERED orders.");
		}
		// TODO: Add check for return window

		// 1. Create the Return Request
		ReturnRequest request = ReturnRequest.builder().order(order)
				.reason(reason).resolution(resolutionType)
				// 💡 FIX APPLIED HERE: Use the enum literal
				.status(ReturnStatus.PENDING).requestedAt(LocalDateTime.now())
				.build();
		ReturnRequest savedRequest = returnRequestRepository.save(request);

		// 2. Update Order Status and Timeline
		updateOrderStatus(orderId, ProductStatus.RETURN_REQUESTED.name());

		return savedRequest;
	}

	@Override
	@Transactional
	public ReturnRequest updateReturnRequestStatus(Long requestId,
			String newStatus, String adminNotes) {
		ReturnRequest request = returnRequestRepository.findById(requestId)
				.orElseThrow(() -> new RuntimeException(
						"Return Request not found with ID: " + requestId));

		// 💡 FIX APPLIED HERE: Convert the incoming String to the Enum
		ReturnStatus processedStatus = ReturnStatus
				.valueOf(newStatus.toUpperCase());

		// Update the request status
		request.setStatus(processedStatus);
		request.setAdminNotes(adminNotes);
		request.setProcessedAt(LocalDateTime.now());

		// Propagate status change to the Order/Timeline
		if (processedStatus == ReturnStatus.APPROVED) {
			// Process refund/exchange setup here
			updateOrderStatus(request.getOrder().getId(),
					ProductStatus.RETURN_APPROVED.name());
		} else if (processedStatus == ReturnStatus.REFUNDED) {
			// Final payment gateway refund call here
			updateOrderStatus(request.getOrder().getId(),
					ProductStatus.REFUNDED.name());
		}

		return returnRequestRepository.save(request);
	}

	// 4. RETRIEVE TIMELINE
	@Override
	public List<OrderTimeline> getOrderTimeline(Long orderId) {
		Order order = getOrderById(orderId);
		return orderTimelineRepository.findByOrderOrderByTimestampAsc(order);
	}
}