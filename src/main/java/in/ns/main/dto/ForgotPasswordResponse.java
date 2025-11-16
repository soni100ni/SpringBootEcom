package in.ns.main.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ForgotPasswordResponse {
    private boolean success;
    private String message;
    private String otp; // Optional: Only for testing; remove in production
}
