package in.ns.main.service;

import java.util.List;

import in.ns.main.dto.AddressRequest;
import in.ns.main.dto.AddressResponse;
import in.ns.main.entity.Address;

public interface AddressService {
	Address addAddress(AddressRequest request, String email);
	List<AddressResponse> getUserAddresses(String email);
	Address setDefaultAddress(Long addressId, String email);
	void deleteAddress(Long addressId, String email);
}
