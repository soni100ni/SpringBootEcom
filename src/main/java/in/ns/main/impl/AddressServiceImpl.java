package in.ns.main.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import in.ns.main.dto.AddressRequest;
import in.ns.main.dto.AddressResponse;
import in.ns.main.entity.Address;
import in.ns.main.entity.User;
import in.ns.main.repository.AddressRepository;
import in.ns.main.repository.UserRepository;
import in.ns.main.service.AddressService;

@Service
public class AddressServiceImpl implements AddressService {

	@Autowired
	private AddressRepository addressRepository;

	@Autowired
	private UserRepository userRepository;

	@Override
	public Address addAddress(AddressRequest request, String email) {
		User user = userRepository.findByEmail(email)
				.orElseThrow(() -> new RuntimeException("User not found"));

		// If new address is default, unset previous default addresses
		if (request.isDefault()) {
			addressRepository.findByUser_Id(user.getId()).forEach(addr -> {
				addr.setDefault(false);
				addressRepository.save(addr);
			});
		}

		Address address = Address.builder().fullName(request.getFullName())
				.phoneNumber(request.getPhoneNumber())
				.pincode(request.getPincode()).city(request.getCity())
				.state(request.getState()).landmark(request.getLandmark())
				.streetAddress(request.getStreetAddress())
				.isDefault(request.isDefault()).user(user).build();

		return addressRepository.save(address);
	}

	@Override
	public List<AddressResponse> getUserAddresses(String email) {
		User user = userRepository.findByEmail(email)
				.orElseThrow(() -> new RuntimeException("User not found"));

		return addressRepository.findByUser_Id(user.getId()).stream()
				.map(addr -> AddressResponse.builder().id(addr.getId())
						.fullName(addr.getFullName())
						.phoneNumber(addr.getPhoneNumber())
						.pincode(addr.getPincode()).city(addr.getCity())
						.state(addr.getState()).landmark(addr.getLandmark())
						.streetAddress(addr.getStreetAddress())
						.isDefault(addr.isDefault()).email(user.getEmail())
						.build())
				.collect(Collectors.toList());
	}

	@Override
	public Address setDefaultAddress(Long addressId, String email) {
		User user = userRepository.findByEmail(email)
				.orElseThrow(() -> new RuntimeException("User not found"));

		List<Address> addresses = addressRepository.findByUser_Id(user.getId());
		for (Address addr : addresses) {
			addr.setDefault(addr.getId().equals(addressId));
			addressRepository.save(addr);
		}

		return addressRepository.findById(addressId)
				.orElseThrow(() -> new RuntimeException("Address not found"));
	}

	@Override
	public void deleteAddress(Long addressId, String email) {
		User user = userRepository.findByEmail(email)
				.orElseThrow(() -> new RuntimeException("User not found"));

		Address address = addressRepository.findById(addressId)
				.orElseThrow(() -> new RuntimeException("Address not found"));

		if (!address.getUser().getId().equals(user.getId())) {
			throw new RuntimeException("Unauthorized access");
		}

		addressRepository.delete(address);
	}
}
