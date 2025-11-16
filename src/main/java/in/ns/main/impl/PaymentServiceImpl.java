package in.ns.main.impl;

import java.math.BigDecimal;
import java.util.Objects;

import org.springframework.stereotype.Service;

import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.model.Refund;
import com.stripe.param.PaymentIntentCreateParams;
import com.stripe.param.RefundCreateParams;

import in.ns.main.entity.Order;
import in.ns.main.entity.PaymentMethodType;
import in.ns.main.entity.ProductStatus;
import in.ns.main.repository.OrderRepository;
import in.ns.main.service.InventoryService; // 💡 NEW IMPORT
import in.ns.main.service.PaymentService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

	private final OrderRepository orderRepository;
	private final InventoryService inventoryService; // 💡 NEW INJECTION

	@Override
	public PaymentIntent createPaymentIntent(Long orderId)
			throws StripeException {
		Order order = orderRepository.findById(orderId)
				.orElseThrow(() -> new RuntimeException("Order not found"));

		// Set method type for online payment and save before calling Stripe
		order.setPaymentMethod(PaymentMethodType.STRIPE_CARD);
		orderRepository.save(order);

		PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
				.setAmount(order.getTotalAmount().multiply(new BigDecimal(100))
						.longValue()) // convert to cents
				.setCurrency("usd")
				.setAutomaticPaymentMethods(
						PaymentIntentCreateParams.AutomaticPaymentMethods
								.builder().setEnabled(true).build())
				.build();

		return PaymentIntent.create(params);
	}

	@Override
	public void handlePaymentSuccess(String paymentId, Long orderId,
			String stripePaymentIntentId) {
		Order order = orderRepository.findById(orderId)
				.orElseThrow(() -> new RuntimeException("Order not found"));

		try {
			// 1. VERIFY PAYMENT WITH STRIPE (Security Check)
			PaymentIntent intent = PaymentIntent
					.retrieve(stripePaymentIntentId);

			if (!Objects.equals("succeeded", intent.getStatus())) {
				throw new RuntimeException("Payment Intent (ID: "
						+ stripePaymentIntentId + ") did not succeed. Status: "
						+ intent.getStatus());
			}

			// 2. VERIFY AMOUNT (Security check against request tampering)
			Long expectedAmountCents = order.getTotalAmount()
					.multiply(new BigDecimal(100)).longValue();

			if (!Objects.equals(expectedAmountCents, intent.getAmount())) {
				throw new RuntimeException(
						"Amount mismatch. Expected: " + expectedAmountCents
								+ " actual: " + intent.getAmount());
			}

			// 3. PERSIST AND UPDATE LOCAL STATE
			// 💡 DEDUCT STOCK AFTER SUCCESSFUL PAYMENT VERIFICATION
			inventoryService.deductStock(orderId);

			order.setStripePaymentIntentId(stripePaymentIntentId);
			order.setStatus(ProductStatus.PAYMENT_CONFIRMED); // Successful
																// payment
																// status
			orderRepository.save(order);

		} catch (StripeException e) {
			throw new RuntimeException(
					"Failed to verify payment with Stripe: " + e.getMessage(),
					e);
		}
	}

	@Override
	public void handleCashOnDelivery(Long orderId) {
		Order order = orderRepository.findById(orderId)
				.orElseThrow(() -> new RuntimeException("Order not found"));

		// 1. Set the payment method
		order.setPaymentMethod(PaymentMethodType.CASH_ON_DELIVERY);

		// 2. Set status to PENDING_PAYMENT (using the new enum value)
		order.setStatus(ProductStatus.PENDING_PAYMENT);
		orderRepository.save(order);
	}

	@Override
	public void cancelOrder(Long orderId) {
		Order order = orderRepository.findById(orderId)
				.orElseThrow(() -> new RuntimeException("Order not found."));

		// Check if the order is in a cancellable state
		if (order.getStatus() == ProductStatus.PACKING
				|| order.getStatus() == ProductStatus.SHIPPED
				|| order.getStatus() == ProductStatus.OUT_FOR_DELIVERY) {

			throw new RuntimeException("Order cannot be cancelled. Status: "
					+ order.getStatus().getDisplayName());
		}

		// Handle refund if payment was made via Stripe
		if (order.getPaymentMethod() == PaymentMethodType.STRIPE_CARD
				&& order.getStatus() == ProductStatus.PAYMENT_CONFIRMED) {

			String paymentIntentId = order.getStripePaymentIntentId();

			if (paymentIntentId == null) {
				// Should not happen if logic is followed, but handles a safety
				// case
				throw new RuntimeException(
						"Online paid order missing Stripe Intent ID for refund.");
			}

			try {
				// Call Stripe to issue a full refund
				RefundCreateParams params = RefundCreateParams.builder()
						.setPaymentIntent(paymentIntentId)
						.setReason(
								RefundCreateParams.Reason.REQUESTED_BY_CUSTOMER)
						.build();

				Refund refund = Refund.create(params);
				// Optionally check refund.getStatus() here (e.g., 'succeeded')

			} catch (StripeException e) {
				// If refund fails (e.g., card error), log and re-throw,
				// preventing cancellation
				throw new RuntimeException(
						"Failed to process refund with Stripe for Order ID "
								+ orderId + ". Error: " + e.getMessage(),
						e);
			}
		}

		// 💡 RELEASE STOCK BEFORE CANCELLATION
		inventoryService.releaseStock(orderId);

		// Update the order status to CANCELLED
		order.setStatus(ProductStatus.CANCELLED);
		orderRepository.save(order);
	}
}
