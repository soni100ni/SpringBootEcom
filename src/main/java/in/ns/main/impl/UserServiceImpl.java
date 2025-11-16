package in.ns.main.impl;

import java.util.HashSet;
import java.util.Set;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional; // Import Transactional

import in.ns.main.dto.AddressRequest; // 💡 NEW IMPORT
import in.ns.main.dto.UpdateProfileRequest;
import in.ns.main.entity.Role;
import in.ns.main.entity.User;
import in.ns.main.repository.UserRepository;
import in.ns.main.service.AddressService; // 💡 NEW IMPORT
import in.ns.main.service.UserService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final AddressService addressService; // 💡 NEW: Inject
													// AddressService

	@Override
	@Transactional // Ensure both User and Address saves are transactional
	public User registerUser(User user) {
		if (userRepository.existsByUsername(user.getUsername())) {
			throw new IllegalArgumentException("Username already taken");
		}
		if (userRepository.existsByEmail(user.getEmail())) {
			throw new IllegalArgumentException("Email already registered");
		}

		// Encode password
		user.setPassword(passwordEncoder.encode(user.getPassword()));

		// Assign ROLE_USER if roles not provided
		if (user.getRoles() == null || user.getRoles().isEmpty()) {
			Set<Role> defaultRoles = new HashSet<>();
			defaultRoles.add(Role.USER); // <-- fixed
			user.setRoles(defaultRoles);
		}

		// 1. Save the new User entity first
		User savedUser = userRepository.save(user);

		// 2. 💡 FIX: Save the default address from the registration payload
		AddressRequest addressReq = new AddressRequest();

		// Map fields from the incoming User entity to the AddressRequest DTO
		addressReq.setFullName(user.getFullName());
		addressReq.setPhoneNumber(user.getPhoneNumber());
		addressReq.setStreetAddress(user.getAddress()); // Assuming
														// user.getAddress()
														// holds streetAddress
		addressReq.setCity(user.getCity());
		addressReq.setState(user.getState());
		addressReq.setPincode(user.getZipCode()); // Assuming zipCode maps to
													// pincode
		addressReq.setLandmark(""); // Default empty, as no field is present in
									// User
		addressReq.setDefault(true); // Set the first address as default

		// Save the address using the AddressService
		addressService.addAddress(addressReq, savedUser.getEmail());

		return savedUser;
	}

	@Override
	public User findByUsername(String username) {
		return userRepository.findByUsername(username)
				.orElseThrow(() -> new RuntimeException("User not found"));
	}

	@Override
	public User getUserByEmail(String email) {
		return userRepository.findByEmail(email)
				.orElseThrow(() -> new RuntimeException("User not found"));
	}

	@Override
	public User updateProfile(UpdateProfileRequest request) {
		User user = getProfile();

		if (request.getFullName() != null)
			user.setFullName(request.getFullName());
		if (request.getEmail() != null)
			user.setEmail(request.getEmail());
		if (request.getPhoneNumber() != null)
			user.setPhoneNumber(request.getPhoneNumber());
		if (request.getAddress() != null)
			user.setAddress(request.getAddress());
		if (request.getCity() != null)
			user.setCity(request.getCity());
		if (request.getState() != null)
			user.setState(request.getState());
		if (request.getCountry() != null)
			user.setCountry(request.getCountry());
		if (request.getZipCode() != null)
			user.setZipCode(request.getZipCode());
		if (request.getProfileImageUrl() != null)
			user.setProfileImageUrl(request.getProfileImageUrl());
		if (request.getDateOfBirth() != null)
			user.setDateOfBirth(request.getDateOfBirth());
		if (request.getGender() != null)
			user.setGender(request.getGender());

		return userRepository.save(user);
	}

	@Override
	public User getProfile() {
		String email = SecurityContextHolder.getContext().getAuthentication()
				.getName();
		return getUserByEmail(email);
	}
}