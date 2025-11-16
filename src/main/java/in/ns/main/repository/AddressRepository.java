package in.ns.main.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import in.ns.main.entity.Address;

public interface AddressRepository extends JpaRepository<Address, Long> {
	List<Address> findByUser_Id(Long userId);
}
