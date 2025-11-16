package in.ns.main.service;

import in.ns.main.dto.UpdateProfileRequest;
import in.ns.main.entity.User;

public interface UserService {
	User registerUser(User user); // encode password + assign ROLE_USER
	User findByUsername(String username);
	User getUserByEmail(String email); // NEW
	User updateProfile(UpdateProfileRequest request);
	User getProfile();
}
