package in.ns.main.dto;

import lombok.Data;

@Data
public class UpdateProfileRequest {
	private String fullName;
	private String email;
	private String phoneNumber;
	private String address;
	private String city;
	private String state;
	private String country;
	private String zipCode;
	private String profileImageUrl;
	private String dateOfBirth;
	private String gender;
}
