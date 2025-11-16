package in.ns.main.service;

import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import in.ns.main.entity.Product;
import in.ns.main.repository.ProductRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class StockMonitorService {
	private final ProductRepository productRepository;
	private static final int THRESHOLD = 5;

	@Scheduled(cron = "0 0 * * * *") // Every hour
	public void checkLowStock() {
		List<Product> lowStock = productRepository
				.findByStockLessThanEqual(THRESHOLD);
		lowStock.forEach(p -> System.out.println("⚠️ Low stock: " + p.getName()
				+ " (" + p.getStock() + " left)"));
	}
}
