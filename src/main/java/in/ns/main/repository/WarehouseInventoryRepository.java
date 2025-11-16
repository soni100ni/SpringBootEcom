package in.ns.main.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import in.ns.main.entity.WarehouseInventory;

public interface WarehouseInventoryRepository
		extends
			JpaRepository<WarehouseInventory, Long> {
	List<WarehouseInventory> findByProductId(Long productId);
}
