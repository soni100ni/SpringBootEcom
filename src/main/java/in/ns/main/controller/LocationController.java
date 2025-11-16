package in.ns.main.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import in.ns.main.dto.LocationRequest;
import in.ns.main.dto.LocationResponse;
import in.ns.main.service.LocationService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/location")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class LocationController {

	private final LocationService locationService;

	@PostMapping
	public ResponseEntity<LocationResponse> getLocation(
			@RequestBody LocationRequest request) {
		// Get username (if logged in)
		String username = "anonymousUser";
		Authentication auth = SecurityContextHolder.getContext()
				.getAuthentication();
		if (auth != null && auth.isAuthenticated()) {
			username = auth.getName();
		}

		LocationResponse response = locationService.updateUserLocation(request,
				username);
		return ResponseEntity.ok(response);
	}
}
