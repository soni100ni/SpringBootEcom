package in.ns.main.dto;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class ProductVariantResponseDTO {
	// 💡 Essential for response, as it's the variant's unique ID
	private Long id;

	private String size;
	private String color;
	private BigDecimal price;
	private Integer stock;
}