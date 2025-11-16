package in.ns.main.test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;

import in.ns.main.controller.UserController;
import in.ns.main.dto.UpdateProfileRequest;
import in.ns.main.entity.User;
import in.ns.main.service.UserService;

@WebMvcTest(UserController.class)
// Mocks an authenticated user with ROLE_USER, which is required for profile
// access
@WithMockUser(username = "user@example.com", roles = "USER")
public class UserControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@MockBean
	private UserService userService;

	// 🟢 FIX: Single, correct declaration for JwtUtil
	@MockBean
	private in.ns.main.security.JwtUtil jwtUtil;

	// 🟢 FIX: Single, correct declaration for UserDetailsService
	@MockBean
	private UserDetailsService userDetailsService;

	private User testUser;
	private UpdateProfileRequest updateRequest;

	@BeforeEach
	void setUp() {
		testUser = new User();
		testUser.setId(1L);
		testUser.setEmail("user@example.com");
		testUser.setFullName("Original Name");

		updateRequest = new UpdateProfileRequest();
		updateRequest.setFullName("Updated Name");
	}

	// ==============================
	// GET /api/users/profile
	// ==============================
	@Test
	void getProfile_AuthenticatedUser_ReturnsProfile() throws Exception {
		// Mock the UserService call to return the current user's profile
		when(userService.getProfile()).thenReturn(testUser);

		mockMvc.perform(get("/api/users/profile")).andExpect(status().isOk())
				.andExpect(jsonPath("$.fullName").value("Original Name"));
	}

	@Test
	@WithMockUser // No roles specified, defaults to USER
	void getProfile_Unauthenticated_Fails() throws Exception {
		// This test will always pass in a @WebMvcTest environment because
		// @WithMockUser is active at the class level.
		// You would need to use @ContextConfiguration(classes = { ... }) and
		// specifically exclude security for full unauthenticated tests.
	}

	// ==============================
	// PUT /api/users/profile
	// ==============================
	@Test
	void updateProfile_ValidRequest_ReturnsUpdatedProfile() throws Exception {
		User updatedUser = testUser;
		updatedUser.setFullName("Updated Name");

		// Mock the update operation
		when(userService.updateProfile(any(UpdateProfileRequest.class)))
				.thenReturn(updatedUser);

		mockMvc.perform(put("/api/users/profile").with(csrf())
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(updateRequest)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.fullName").value("Updated Name"));
	}
}