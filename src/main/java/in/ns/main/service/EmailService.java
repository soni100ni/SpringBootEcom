package in.ns.main.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

	private final JavaMailSender mailSender;

	public EmailService(JavaMailSender mailSender) {
		this.mailSender = mailSender;
	}

	public void sendOtpEmail(String to, String otp) {
		SimpleMailMessage message = new SimpleMailMessage();
		message.setTo(to);
		message.setSubject("Your OTP Code - E-Commerce App");
		message.setText("Dear User,\n\nYour OTP for password reset is: " + otp
				+ "\n\nThis OTP is valid for 5 minutes.\n\nThank you,\nE-Commerce App");
		mailSender.send(message);
	}
}
