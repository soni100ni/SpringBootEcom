package in.ns.main.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Collections;
import java.util.HashSet;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import in.ns.main.dto.AddressRequest;
import in.ns.main.entity.Role;
import in.ns.main.entity.User;
import in.ns.main.impl.UserServiceImpl;
import in.ns.main.repository.UserRepository;
import in.ns.main.service.AddressService;

@ExtendWith(MockitoExtension.class)
public class UserServiceImplTest {

	@Mock
	private UserRepository userRepository;

	@Mock
	private PasswordEncoder passwordEncoder;

	@Mock
	private AddressService addressService;

	@InjectMocks
	private UserServiceImpl userServiceImpl; // The class under test

	private User testUser;
	private final String RAW_PASSWORD = "rawPassword";
	private final String ENCODED_PASSWORD = "encodedPassword123";

	@BeforeEach
	void setUp() {
		testUser = User.builder().username("testuser").email("test@example.com")
				.password(RAW_PASSWORD).fullName("Test User")
				.address("123 Street").zipCode("10001").build();
	}

	// ========================================================================
	// --- Test: registerUser (Successful) ---
	// ========================================================================

	@Test
	void registerUser_Success_ReturnsUserAndSavesAddress() {
		// 1. Setup Mocks
		when(userRepository.existsByUsername(anyString())).thenReturn(false);
		when(userRepository.existsByEmail(anyString())).thenReturn(false);
		when(passwordEncoder.encode(RAW_PASSWORD)).thenReturn(ENCODED_PASSWORD);
		when(userRepository.save(any(User.class))).thenReturn(testUser);

		// Mock AddressService call (it returns void, so verify call later)
		// Note: addressService.addAddress is void

		// 2. Execute
		User registeredUser = userServiceImpl.registerUser(testUser);

		// 3. Verify
		assertNotNull(registeredUser);
		assertEquals(ENCODED_PASSWORD, registeredUser.getPassword(),
				"Password must be encoded.");
		assertTrue(registeredUser.getRoles().contains(Role.USER),
				"Default ROLE_USER must be set.");

		// Verify key interactions
		verify(passwordEncoder, times(1)).encode(RAW_PASSWORD);
		verify(userRepository, times(1)).save(testUser);

		// Verify address service was called correctly with the user's email
		verify(addressService, times(1)).addAddress(any(AddressRequest.class),
				anyString());
	}

	@Test
	void registerUser_Success_UserHasExistingRoles() {
		// Test case where the user payload *already* has roles (e.g., ADMIN)
		testUser.setRoles(new HashSet<>(Collections.singleton(Role.ADMIN)));

		// 1. Setup Mocks
		when(userRepository.existsByUsername(anyString())).thenReturn(false);
		when(userRepository.existsByEmail(anyString())).thenReturn(false);
		when(passwordEncoder.encode(RAW_PASSWORD)).thenReturn(ENCODED_PASSWORD);
		when(userRepository.save(any(User.class))).thenReturn(testUser);

		// 2. Execute
		User registeredUser = userServiceImpl.registerUser(testUser);

		// 3. Verify: The existing role is preserved (not overwritten by default
		// USER role logic)
		assertTrue(registeredUser.getRoles().contains(Role.ADMIN));
		assertEquals(1, registeredUser.getRoles().size());
	}

	// ========================================================================
	// --- Test: registerUser (Failure) ---
	// ========================================================================

	@Test
	void registerUser_Failure_UsernameExists() {
		// 1. Setup Mocks
		when(userRepository.existsByUsername(anyString())).thenReturn(true);

		// 2. Execute & Verify Exception
		assertThrows(IllegalArgumentException.class,
				() -> userServiceImpl.registerUser(testUser),
				"Should throw IllegalArgumentException when username exists.");

		// 3. Verify no save/encode happened
		verify(userRepository, never()).existsByEmail(anyString());
		verify(passwordEncoder, never()).encode(anyString());
		verify(userRepository, never()).save(any(User.class));
	}

	@Test
	void registerUser_Failure_EmailExists() {
		// 1. Setup Mocks
		when(userRepository.existsByUsername(anyString())).thenReturn(false); // Passes
																				// username
																				// check
		when(userRepository.existsByEmail(anyString())).thenReturn(true); // Fails
																			// email
																			// check

		// 2. Execute & Verify Exception
		assertThrows(IllegalArgumentException.class,
				() -> userServiceImpl.registerUser(testUser),
				"Should throw IllegalArgumentException when email exists.");

		// 3. Verify no save/encode happened
		verify(passwordEncoder, never()).encode(anyString());
		verify(userRepository, never()).save(any(User.class));
	}
}