package in.ns.main.dto;

import lombok.Data;

@Data
public class VerifyOtpRequest {
	private String email;
	private String otp;
}
