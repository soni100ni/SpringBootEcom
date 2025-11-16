package in.ns.main.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AddressResponse {
	private Long id;
	private String fullName;
	private String email;
	private String phoneNumber;
	private String pincode;
	private String city;
	private String state;
	private String landmark;
	private String streetAddress;
	private boolean isDefault;
}
