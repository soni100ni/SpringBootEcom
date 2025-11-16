package in.ns.main.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import in.ns.main.dto.AddressRequest;
import in.ns.main.dto.AddressResponse;
import in.ns.main.entity.Address;
import in.ns.main.service.AddressService;
// Removed unused imports: JwtUtil, HttpServletRequest

@RestController
@RequestMapping("/api/addresses")
@CrossOrigin(origins = "*")
public class AddressController {

	private final AddressService addressService;
	// private final JwtUtil jwtUtil; // Removed, no longer needed

	// Use constructor injection for all final dependencies (best practice)
	@Autowired
	public AddressController(AddressService addressService) {
		this.addressService = addressService;
		// this.jwtUtil = jwtUtil; // If you still need JwtUtil elsewhere, use
		// @RequiredArgsConstructor or inject it.
	}

	// ❌ DELETED: Manual getEmail(HttpServletRequest) helper method

	// 1. Add Address
	@PostMapping
	public ResponseEntity<Address> addAddress(@RequestBody AddressRequest req,
			@AuthenticationPrincipal UserDetails user) { // 💡 FIX: Use
															// @AuthenticationPrincipal
		String email = user.getUsername();
		return ResponseEntity.ok(addressService.addAddress(req, email));
	}

	// 2. Get User Addresses
	@GetMapping
	public ResponseEntity<List<AddressResponse>> getUserAddresses(
			@AuthenticationPrincipal UserDetails user) { // 💡 FIX: Use
															// @AuthenticationPrincipal
		String email = user.getUsername();
		return ResponseEntity.ok(addressService.getUserAddresses(email));
	}

	// 3. Set Default Address
	@PutMapping("/{id}/default")
	public ResponseEntity<Address> setDefault(@PathVariable Long id,
			@AuthenticationPrincipal UserDetails user) { // 💡 FIX: Use
															// @AuthenticationPrincipal
		String email = user.getUsername();
		return ResponseEntity.ok(addressService.setDefaultAddress(id, email));
	}

	// 4. Delete Address
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteAddress(@PathVariable Long id,
			@AuthenticationPrincipal UserDetails user) { // 💡 FIX: Use
															// @AuthenticationPrincipal
		String email = user.getUsername();
		addressService.deleteAddress(id, email);
		return ResponseEntity.noContent().build();
	}
}