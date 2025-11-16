package in.ns.main.entity;

import java.math.BigDecimal;

public enum PaymentMethodType {

	STRIPE_CARD("Credit/Debit Card", true, "Pay securely using your card.",
			BigDecimal.valueOf(0.0), true), CASH_ON_DELIVERY("Cash on Delivery",
					false, "Pay with cash upon delivery.",
					BigDecimal.valueOf(0.0), false), PAYPAL("PayPal", true,
							"Pay using your PayPal account.",
							BigDecimal.valueOf(0.0),
							false), BANK_TRANSFER("Bank Transfer", false,
									"Transfer directly to our bank account.",
									BigDecimal.valueOf(0.0),
									false), AMAZON_PAY("Amazon Pay", true,
											"Use your Amazon account balance.",
											BigDecimal.valueOf(0.0),
											false), GIFT_CARD("Gift Card", true,
													"Redeem your gift card balance.",
													BigDecimal.valueOf(0.0),
													false),

	GOOGLE_PAY("Google Pay (UPI/QR)", true,
			"Pay via Google Pay using UPI or QR.", BigDecimal.valueOf(0.0),
			false), PHONE_PE("PhonePe (UPI/QR)", true,
					"Pay via PhonePe using UPI or QR.", BigDecimal.valueOf(0.0),
					false), PAYTM_QR("Paytm QR", true,
							"Scan Paytm QR code to pay.",
							BigDecimal.valueOf(0.0), false);

	private final String displayName;
	private final boolean online;
	private final String description;
	private final BigDecimal transactionFee;
	private final boolean defaultMethod;

	PaymentMethodType(String displayName, boolean online, String description,
			BigDecimal transactionFee, boolean defaultMethod) {
		this.displayName = displayName;
		this.online = online;
		this.description = description;
		this.transactionFee = transactionFee;
		this.defaultMethod = defaultMethod;
	}

	public String getDisplayName() {
		return displayName;
	}

	public boolean isOnline() {
		return online;
	}

	public String getDescription() {
		return description;
	}

	public BigDecimal getTransactionFee() {
		return transactionFee;
	}

	public boolean isDefaultMethod() {
		return defaultMethod;
	}

	@Override
	public String toString() {
		return displayName;
	}

	// Get all online methods
	public static PaymentMethodType[] onlineMethods() {
		return java.util.Arrays.stream(values())
				.filter(PaymentMethodType::isOnline)
				.toArray(PaymentMethodType[]::new);
	}

}
