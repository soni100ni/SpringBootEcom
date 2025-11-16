package in.ns.main.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import in.ns.main.entity.Warehouse;

public interface WarehouseRepository extends JpaRepository<Warehouse, Long> {

}
