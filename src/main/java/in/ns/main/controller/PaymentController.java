package in.ns.main.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;

import in.ns.main.service.PaymentService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

	private final PaymentService paymentService;

	@Value("${stripe.api.key}")
	private String stripeKey;

	@PostConstruct
	public void init() {
		Stripe.apiKey = stripeKey;
	}

	/**
	 * STRIPE: Creates a Payment Intent for a specific orderId. Endpoint: POST
	 * /api/payments/stripe/create-intent/{orderId}
	 */
	@PostMapping("/stripe/create-intent/{orderId}")
	public ResponseEntity<?> createPaymentIntent(@PathVariable Long orderId) {
		try {
			PaymentIntent intent = paymentService.createPaymentIntent(orderId);

			Map<String, Object> resp = new HashMap<>();
			resp.put("clientSecret", intent.getClientSecret());
			resp.put("id", intent.getId());
			return ResponseEntity.ok(resp);

		} catch (StripeException e) {
			return ResponseEntity.status(500)
					.body(Map.of("error",
							"Stripe API failed to create Payment Intent: "
									+ e.getMessage()));
		} catch (RuntimeException e) {
			return ResponseEntity.status(404)
					.body(Map.of("error", e.getMessage()));
		}
	}

	/**
	 * STRIPE: Handles the client callback after a successful Stripe payment.
	 * Endpoint: POST /api/payments/stripe/payment-success Request Body: {
	 * "paymentId": "pi_...", "orderId": 1 }
	 */
	@PostMapping("/stripe/payment-success")
	public ResponseEntity<?> handlePaymentSuccess(
			@RequestBody Map<String, Object> body) {

		String paymentId = (String) body.get("paymentId");
		Long orderId = ((Number) body.get("orderId")).longValue();

		if (paymentId == null || orderId == null) {
			return ResponseEntity.badRequest()
					.body(Map.of("error", "Missing paymentId or orderId"));
		}

		try {
			// paymentId is the Stripe Intent ID which is passed as the
			// stripePaymentIntentId argument
			paymentService.handlePaymentSuccess(paymentId, orderId, paymentId);
			return ResponseEntity.ok(Map.of("message",
					"Payment confirmed and order status updated"));
		} catch (RuntimeException e) {
			// Catches verification errors or Order Not Found
			return ResponseEntity.status(400).body(Map.of("error",
					"Payment confirmation failed: " + e.getMessage()));
		}
	}

	/**
	 * CASH ON DELIVERY: Handles order placement with COD. Endpoint: POST
	 * /api/payments/cod/place-order/{orderId}
	 */
	@PostMapping("/cod/place-order/{orderId}")
	public ResponseEntity<?> placeOrderWithCOD(@PathVariable Long orderId) {
		try {
			paymentService.handleCashOnDelivery(orderId);
			return ResponseEntity.ok(Map.of("message",
					"Order placed successfully with Cash on Delivery (Payment Pending)"));
		} catch (RuntimeException e) {
			return ResponseEntity.status(404)
					.body(Map.of("error", e.getMessage()));
		}
	}

	@DeleteMapping("/order/{orderId}")
	public ResponseEntity<?> cancelOrder(@PathVariable Long orderId) {
		try {
			paymentService.cancelOrder(orderId);
			return ResponseEntity.ok(Map.of("message", "Order ID " + orderId
					+ " has been successfully cancelled."));
		} catch (RuntimeException e) {
			// Returns 400 Bad Request if the order cannot be canceled (e.g.,
			// already shipped)
			return ResponseEntity.status(400).body(
					Map.of("error", "Cancellation failed: " + e.getMessage()));
		}
	}

}