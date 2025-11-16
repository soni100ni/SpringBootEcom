package in.ns.main.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import in.ns.main.dto.UpdateProfileRequest;
import in.ns.main.entity.User;
import in.ns.main.service.UserService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@CrossOrigin
public class UserController {

	private final UserService userService;

	@GetMapping("/profile")
	public ResponseEntity<User> getProfile() {
		return ResponseEntity.ok(userService.getProfile());
	}

	@PutMapping("/profile")
	public ResponseEntity<User> updateProfile(
			@RequestBody UpdateProfileRequest request) {
		return ResponseEntity.ok(userService.updateProfile(request));
	}
}
