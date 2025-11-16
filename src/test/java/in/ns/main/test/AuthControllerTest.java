package in.ns.main.test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;

import in.ns.main.controller.AuthController;
import in.ns.main.dto.TokenRefreshRequest;
import in.ns.main.entity.Role;
import in.ns.main.entity.User;
import in.ns.main.security.JwtUtil;
import in.ns.main.service.UserService;

@WebMvcTest(AuthController.class)
@WithMockUser // Bypasses the need for a valid JWT filter chain during testing
				// the controller
public class AuthControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@MockBean
	private UserService userService;

	@MockBean
	private AuthenticationManager authManager;

	@MockBean
	private JwtUtil jwtUtil;

	// Helper method to create a user payload
	private User createTestUser() {
		User user = new User();
		user.setEmail("test@example.com");
		user.setPassword("password123");
		user.setUsername("testuser");
		Set<Role> roles = new HashSet<>(Collections.singleton(Role.USER));
		user.setRoles(roles);
		return user;
	}

	// ==============================
	// 1. /api/auth/register Test
	// ==============================
	@Test
	void register_SuccessfulRegistration_ReturnsUser() throws Exception {
		User newUser = createTestUser();
		User savedUser = createTestUser();
		savedUser.setId(1L);

		// Mock the UserService call
		when(userService.registerUser(any(User.class))).thenReturn(savedUser);

		mockMvc.perform(post("/api/auth/register").with(csrf())
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(newUser)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.email").value(savedUser.getEmail()));

		verify(userService, times(1)).registerUser(any(User.class));
	}

	@Test
	void register_RegistrationFailure_ReturnsBadRequest() throws Exception {
		User newUser = createTestUser();
		String errorMessage = "Username already taken";

		// Mock failure
		when(userService.registerUser(any(User.class)))
				.thenThrow(new IllegalArgumentException(errorMessage));

		mockMvc.perform(post("/api/auth/register").with(csrf())
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(newUser)))

				// 🟢 FIX 1: Expect 400 Bad Request, not 500
				.andExpect(status().isBadRequest())
				// 🟢 FIX 2: Check the body content for the error message
				.andExpect(content().string(errorMessage));

		verify(userService, times(1)).registerUser(any(User.class));
	}

	// ==============================
	// 2. /api/auth/login Tests
	// ==============================
	@Test
	void login_SuccessfulAuthentication_ReturnsTokens() throws Exception {
		User user = createTestUser();
		String expectedAccessToken = "mocked.access.token";
		String expectedRefreshToken = "mocked.refresh.token";
		Set<Role> userRoles = user.getRoles();

		// 🟢 FIX 1: Mock authenticate() to return a successful Authentication
		// object.
		// We mock the return value to be a valid token to allow execution to
		// proceed.
		when(authManager
				.authenticate(any(UsernamePasswordAuthenticationToken.class)))
				.thenReturn(new UsernamePasswordAuthenticationToken(
						user.getEmail(), user.getPassword()));

		// 2. Mock UserService to return user details
		when(userService.getUserByEmail(user.getEmail())).thenReturn(user);

		// 3. Mock JwtUtil using the precise arguments (email and roles)
		when(jwtUtil.generateAccessToken(user.getEmail(), userRoles))
				.thenReturn(expectedAccessToken);
		when(jwtUtil.generateRefreshToken(user.getEmail(), userRoles))
				.thenReturn(expectedRefreshToken);

		mockMvc.perform(post("/api/auth/login").with(csrf())
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(user)))

				.andExpect(status().isOk())
				.andExpect(jsonPath("$.accessToken").value(expectedAccessToken))
				.andExpect(
						jsonPath("$.refreshToken").value(expectedRefreshToken));

		verify(authManager, times(1))
				.authenticate(any(UsernamePasswordAuthenticationToken.class));
		// Verify user details were fetched
		verify(userService, times(1)).getUserByEmail(user.getEmail());
	}

	@Test
	void login_InvalidCredentials_ReturnsUnauthorized() throws Exception {
		User user = createTestUser();

		// 1. Mock AuthenticationManager failure
		doThrow(new BadCredentialsException("Invalid credentials"))
				.when(authManager)
				.authenticate(any(UsernamePasswordAuthenticationToken.class));

		mockMvc.perform(post("/api/auth/login").with(csrf())
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(user)))
				.andExpect(status().isUnauthorized())
				.andExpect(content().string("Invalid email/password"));

		verify(userService, never()).getUserByEmail(anyString());
	}

	// ==============================
	// 3. /api/auth/refresh-token Tests
	// ==============================
	@Test
	void refreshToken_ValidToken_ReturnsNewAccessToken() throws Exception {
		User user = createTestUser();
		String oldRefreshToken = "valid.refresh.token";
		String newAccessToken = "new.access.token";

		TokenRefreshRequest request = new TokenRefreshRequest();
		request.setRefreshToken(oldRefreshToken);

		// 1. Mock JwtUtil validation/extraction
		when(jwtUtil.validateToken(oldRefreshToken)).thenReturn(true);
		when(jwtUtil.extractUsername(oldRefreshToken))
				.thenReturn(user.getEmail());

		// 2. Mock UserService
		when(userService.getUserByEmail(user.getEmail())).thenReturn(user);

		// 3. Mock JwtUtil new access token generation
		when(jwtUtil.generateAccessToken(anyString(), anySet()))
				.thenReturn(newAccessToken);

		mockMvc.perform(post("/api/auth/refresh-token").with(csrf())
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.accessToken").value(newAccessToken))
				.andExpect(jsonPath("$.refreshToken").value(oldRefreshToken));

		verify(jwtUtil, times(1)).validateToken(oldRefreshToken);
	}

	@Test
	void refreshToken_InvalidToken_ReturnsUnauthorized() throws Exception {
		String invalidRefreshToken = "invalid.refresh.token";
		TokenRefreshRequest request = new TokenRefreshRequest();
		request.setRefreshToken(invalidRefreshToken);

		// 1. Mock JwtUtil validation failure
		when(jwtUtil.validateToken(invalidRefreshToken)).thenReturn(false);

		mockMvc.perform(post("/api/auth/refresh-token").with(csrf())
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isUnauthorized())
				.andExpect(content().string("Invalid refresh token"));

		verify(userService, never()).getUserByEmail(anyString());
	}
}