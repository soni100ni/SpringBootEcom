package in.ns.main.service;

public interface InventoryService {
	// Deducts stock (hard commit) after successful payment
	void deductStock(Long orderId);

	// Releases stock back to inventory on order cancellation
	void releaseStock(Long orderId);

	// *Optional but Recommended: Auto Cart Update check (before checkout)*
	void checkAndValidateCartStock(String userEmail);
}