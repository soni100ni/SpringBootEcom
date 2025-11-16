// File: in/ns/main/entity/ReturnRequest.java
package in.ns.main.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated; // 💡 Ensure this is imported
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "return_requests")
public class ReturnRequest {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@OneToOne
	private Order order;

	private String reason;

	// 💡 FIX: Change type to ReturnStatus and use @Enumerated
	@Enumerated(EnumType.STRING)
	private ReturnStatus status;

	private String resolution;
	private String adminNotes;

	private LocalDateTime requestedAt;
	private LocalDateTime processedAt;
}