package in.ns.main.service;

import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;

public interface PaymentService {
	PaymentIntent createPaymentIntent(Long orderId) throws StripeException;

	// Updated signature: Pass Stripe ID for verification and persistence
	void handlePaymentSuccess(String paymentId, Long orderId,
			String stripePaymentIntentId);

	// New: Method for Cash on Delivery
	void handleCashOnDelivery(Long orderId);

	void cancelOrder(Long orderId);

}