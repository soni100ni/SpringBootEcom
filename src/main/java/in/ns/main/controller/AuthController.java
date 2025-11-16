package in.ns.main.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import in.ns.main.dto.TokenRefreshRequest;
import in.ns.main.dto.TokenRefreshResponse;
import in.ns.main.entity.User;
import in.ns.main.security.JwtUtil;
import in.ns.main.service.UserService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

	private final UserService userService;
	private final AuthenticationManager authManager;
	private final JwtUtil jwtUtil;

	// in in.ns.main.controller.AuthController
	@PostMapping("/register")
	public ResponseEntity<?> register(@RequestBody User user) {
		try {
			User savedUser = userService.registerUser(user);
			return ResponseEntity.ok(savedUser);
		} catch (IllegalArgumentException e) {
			// 🚨 FIX: Return 400 Bad Request for client-side validation errors
			return ResponseEntity.status(400).body(e.getMessage());
		}
	}

	@PostMapping("/login")
	public ResponseEntity<?> login(@RequestBody User user) {
		try {
			authManager.authenticate(new UsernamePasswordAuthenticationToken(
					user.getEmail(), user.getPassword()));

			User dbUser = userService.getUserByEmail(user.getEmail());

			String accessToken = jwtUtil.generateAccessToken(dbUser.getEmail(),
					dbUser.getRoles());
			String refreshToken = jwtUtil
					.generateRefreshToken(dbUser.getEmail(), dbUser.getRoles());

			return ResponseEntity.ok(Map.of("accessToken", accessToken,
					"refreshToken", refreshToken));
		} catch (AuthenticationException e) {
			return ResponseEntity.status(401).body("Invalid email/password");
		}
	}

	@PostMapping("/refresh-token")
	public ResponseEntity<?> refreshToken(
			@RequestBody TokenRefreshRequest request) {
		String refreshToken = request.getRefreshToken();

		if (!jwtUtil.validateToken(refreshToken)) {
			return ResponseEntity.status(401).body("Invalid refresh token");
		}

		String email = jwtUtil.extractUsername(refreshToken);
		User user = userService.getUserByEmail(email);

		String newAccessToken = jwtUtil.generateAccessToken(user.getEmail(),
				user.getRoles());

		return ResponseEntity
				.ok(new TokenRefreshResponse(newAccessToken, refreshToken));
	}
}
