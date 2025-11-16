package in.ns.main.entity;

/**
 * Represents the full lifecycle of a product in an e-commerce system (similar
 * to Amazon’s internal workflow).
 * 
 * Covers both order flow states and product availability.
 */
public enum ProductStatus {

	// 🛒 Product Availability
	IN_STOCK("In Stock", "Product is available for purchase."), LIMITED_STOCK(
			"Limited Stock",
			"Only a few units left in stock."), OUT_OF_STOCK("Out of Stock",
					"Product is temporarily unavailable."), DISCONTINUED(
							"Discontinued",
							"Product has been permanently discontinued."),

	// 💳 Order Lifecycle
	PENDING_PAYMENT("Pending Payment",
			"Awaiting payment confirmation."), PAYMENT_CONFIRMED(
					"Payment Confirmed",
					"Payment verified, preparing for shipment."), PACKING(
							"Packing",
							"Product is being packed in the warehouse."), SHIPPED(
									"Shipped",
									"Product has left the warehouse and is in transit."), OUT_FOR_DELIVERY(
											"Out for Delivery",
											"Product is out with the delivery agent."), DELIVERED(
													"Delivered",
													"Product successfully delivered to the customer."),

	// 🔁 Return/Refund
	RETURN_REQUESTED("Return Requested",
			"Customer has initiated a return."), RETURN_APPROVED(
					"Return Approved",
					"Return has been approved by seller/admin."), RETURNED(
							"Returned",
							"Product returned to seller."), REFUNDED("Refunded",
									"Customer refund has been processed."),

	// ❌ Exceptions
	CANCELLED("Cancelled",
			"Order was cancelled by customer or seller."), FAILED("Failed",
					"Order failed due to payment or system issue.");

	private final String displayName;
	private final String description;

	ProductStatus(String displayName, String description) {
		this.displayName = displayName;
		this.description = description;
	}

	public String getDisplayName() {
		return displayName;
	}

	public String getDescription() {
		return description;
	}

	// ✅ Business logic helper methods

	/** Whether this status represents an active order. */
	public boolean isActiveOrder() {
		return this == PENDING_PAYMENT || this == PAYMENT_CONFIRMED
				|| this == PACKING || this == SHIPPED
				|| this == OUT_FOR_DELIVERY;
	}

	/** Whether this status means the product is available for sale. */
	public boolean isAvailable() {
		return this == IN_STOCK || this == LIMITED_STOCK;
	}

	/** Whether this status means the order is completed successfully. */
	public boolean isCompleted() {
		return this == DELIVERED || this == REFUNDED;
	}

	/** Whether this status means the product/order is no longer active. */
	public boolean isInactive() {
		return this == OUT_OF_STOCK || this == DISCONTINUED || this == CANCELLED
				|| this == FAILED;
	}

	@Override
	public String toString() {
		return displayName;
	}

	/**
	 * Converts a string (like from API input) to ProductStatus safely.
	 * Case-insensitive, returns null if not found.
	 */
	public static ProductStatus fromString(String status) {
		if (status == null)
			return null;
		for (ProductStatus s : ProductStatus.values()) {
			if (s.name().equalsIgnoreCase(status)
					|| s.displayName.equalsIgnoreCase(status)) {
				return s;
			}
		}
		return null;
	}
}
