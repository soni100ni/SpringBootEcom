package in.ns.main.config;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;

import in.ns.main.security.JwtAuthenticationFilter;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

	private final JwtAuthenticationFilter jwtAuthenticationFilter;
	private final UserDetailsService userDetailsService;

	public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter,
			UserDetailsService userDetailsService) {
		this.jwtAuthenticationFilter = jwtAuthenticationFilter;
		this.userDetailsService = userDetailsService;
	}

	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
		http.csrf(csrf -> csrf.disable())
				.cors(cors -> cors.configurationSource(request -> {
					CorsConfiguration config = new CorsConfiguration();
					config.setAllowedOrigins(List.of("http://localhost:5173")); // Frontend
																				// URL
					config.setAllowedMethods(
							List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
					config.setAllowedHeaders(List.of("*"));
					config.setAllowCredentials(true);
					return config;
				}))
				.sessionManagement(session -> session
						.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.authorizeHttpRequests(auth -> auth

						// 🔓 Public endpoints
						.requestMatchers("/api/auth/**", "/v3/api-docs/**",
								"/swagger-ui/**", "/swagger-ui.html",
								"/uploads/**", "/images/**")
						.permitAll()

						// 🛒 Product endpoints
						.requestMatchers(HttpMethod.GET, "/api/products/**",
								"/api/variants/product/**")
						.permitAll()
						.requestMatchers(HttpMethod.POST, "/api/products/**")
						.hasRole("ADMIN")
						.requestMatchers(HttpMethod.PUT, "/api/products/**")
						.hasRole("ADMIN")
						.requestMatchers(HttpMethod.DELETE, "/api/products/**")
						.hasRole("ADMIN")

						// 📦 Variant endpoints
						.requestMatchers(HttpMethod.POST,
								"/api/variants/create/**")
						.hasRole("ADMIN")
						.requestMatchers(HttpMethod.PUT, "/api/variants/**")
						.hasRole("ADMIN")
						.requestMatchers(HttpMethod.DELETE, "/api/variants/**")
						.hasRole("ADMIN")

						// ⭐ Reviews
						.requestMatchers(HttpMethod.POST,
								"/api/products/*/review")
						.hasAnyRole("USER", "ADMIN")

						// 🚚 Order management
						.requestMatchers(HttpMethod.PUT, "/api/orders/**")
						.hasRole("ADMIN")
						.requestMatchers(HttpMethod.GET,
								"/api/orders/*/timeline")
						.authenticated()

						// 🔁 Returns
						.requestMatchers(HttpMethod.POST, "/api/returns")
						.authenticated()
						.requestMatchers(HttpMethod.PUT, "/api/returns/**")
						.hasRole("ADMIN")

						// 💳 Payments, Cart, Address, Delivery, Wishlist, etc.
						.requestMatchers("/api/orders/**", "/api/cart/**",
								"/api/payments/**", "/api/addresses/**",
								"/api/location/**", "/api/users/profile",
								"/api/users/change-password",
								"/api/wishlist/**", "/api/delivery/**",
								"/api/returns/**")
						.authenticated()

						// Catch-all rule (any other API)
						.anyRequest().authenticated())
				.authenticationProvider(authenticationProvider())
				.addFilterBefore(jwtAuthenticationFilter,
						UsernamePasswordAuthenticationFilter.class);

		return http.build();
	}

	@Bean
	public AuthenticationProvider authenticationProvider() {
		DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
		provider.setUserDetailsService(userDetailsService);
		provider.setPasswordEncoder(passwordEncoder());
		return provider;
	}

	@Bean
	public AuthenticationManager authenticationManager(
			AuthenticationConfiguration config) throws Exception {
		return config.getAuthenticationManager();
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}
}
