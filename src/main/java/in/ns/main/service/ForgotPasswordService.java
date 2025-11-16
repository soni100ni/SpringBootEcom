package in.ns.main.service;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import in.ns.main.dto.ForgotPasswordRequest;
import in.ns.main.dto.ResetPasswordRequest;
import in.ns.main.dto.VerifyOtpRequest;
import in.ns.main.entity.User;
import in.ns.main.repository.UserRepository;

@Service
public class ForgotPasswordService {

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private EmailService emailService;

	@Autowired
	private PasswordEncoder passwordEncoder;

	// Store OTP temporarily (you can use Redis in production)
	private Map<String, String> otpStorage = new HashMap<>();

	public String sendOtp(ForgotPasswordRequest request) {
		User user = userRepository.findByEmail(request.getEmail())
				.orElseThrow(() -> new RuntimeException("User not found"));

		String otp = String.format("%06d", new Random().nextInt(999999));
		otpStorage.put(request.getEmail(), otp);

		emailService.sendOtpEmail(request.getEmail(), otp);

		return "OTP sent successfully to " + request.getEmail();
	}

	public String verifyOtp(VerifyOtpRequest request) {
		String storedOtp = otpStorage.get(request.getEmail());
		if (storedOtp == null) {
			throw new RuntimeException("OTP expired or not found");
		}

		if (!storedOtp.equals(request.getOtp())) {
			throw new RuntimeException("Invalid OTP");
		}

		// OTP verified — remove it to prevent reuse
		otpStorage.remove(request.getEmail());
		return "OTP verified successfully";
	}

	public String resetPassword(ResetPasswordRequest request) {
		User user = userRepository.findByEmail(request.getEmail())
				.orElseThrow(() -> new RuntimeException("User not found"));

		user.setPassword(passwordEncoder.encode(request.getNewPassword()));
		userRepository.save(user);

		return "Password reset successfully";
	}
}
