package in.ns.main.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AddressRequest {
	private String fullName;
	private String phoneNumber;
	private String pincode;
	private String city;
	private String state;
	private String landmark;
	private String streetAddress;
	private boolean isDefault;
}
