// File: in/ns/main/dto/ReturnRequestDto.java
package in.ns.main.dto;

import lombok.Data;

/**
 * DTO for handling the input payload when a customer requests a return.
 */
@Data
public class ReturnRequestDto {
	private Long orderId;
	private String reason; // e.g., "Item too large", "Defective"
	private String resolutionType; // e.g., "Refund", "Exchange"
}