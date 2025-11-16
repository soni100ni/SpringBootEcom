package in.ns.main.security;

import java.security.Key;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import in.ns.main.entity.Role;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtil {

	private final Key key;

	private final long accessTokenExpirationMs;
	private final long refreshTokenExpirationMs;

	public JwtUtil(@Value("${jwt.secret}") String secret,
			@Value("${jwt.access.expiration-ms:900000}") long accessTokenExpirationMs, // 15
																						// min
			@Value("${jwt.refresh.expiration-ms:604800000}") long refreshTokenExpirationMs // 7
																							// days
	) {
		this.key = Keys.hmacShaKeyFor(secret.getBytes());
		this.accessTokenExpirationMs = accessTokenExpirationMs;
		this.refreshTokenExpirationMs = refreshTokenExpirationMs;
	}

	// 🟢 Generate Access Token (short-lived)
	public String generateAccessToken(String username, Set<Role> roles) {
		return generateToken(username, roles, accessTokenExpirationMs);
	}

	// 🟢 Generate Refresh Token (long-lived)
	public String generateRefreshToken(String username, Set<Role> roles) {
		return generateToken(username, roles, refreshTokenExpirationMs);
	}

	// 🔹 Common Token Generator
	private String generateToken(String username, Set<Role> roles,
			long expiration) {
		Date now = new Date();
		Date exp = new Date(now.getTime() + expiration);

		Claims claims = Jwts.claims().setSubject(username);
		claims.put("roles",
				roles.stream().map(Role::name).collect(Collectors.toList()));

		return Jwts.builder().setClaims(claims).setIssuedAt(now)
				.setExpiration(exp).signWith(key, SignatureAlgorithm.HS512)
				.compact();
	}

	// 🔹 Extract Username
	public String extractUsername(String token) {
		return extractAllClaims(token).getSubject();
	}

	// 🔹 Extract Roles
	@SuppressWarnings("unchecked")
	public Set<Role> extractRoles(String token) {
		Claims claims = extractAllClaims(token);
		List<String> rolesList = (List<String>) claims.get("roles");
		return rolesList.stream().map(String::toUpperCase).map(Role::valueOf)
				.collect(Collectors.toSet());
	}

	// 🔹 Validate Token
	public boolean validateToken(String token) {
		try {
			extractAllClaims(token);
			return true;
		} catch (JwtException | IllegalArgumentException e) {
			return false;
		}
	}

	// 🔹 Extract All Claims
	private Claims extractAllClaims(String token) {
		return Jwts.parserBuilder().setSigningKey(key).build()
				.parseClaimsJws(token).getBody();
	}
}
