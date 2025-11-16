package in.ns.main.dto;

import lombok.Data;

@Data
public class ResetPasswordRequest {
	private String email;
	private String newPassword;
}
