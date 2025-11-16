package in.ns.main.dto;

import java.math.BigDecimal;
import java.util.List;

import lombok.Data;

@Data
public class ProductResponseDTO {
	private Long id;

	private String name;
	private String description;
	private BigDecimal price;
	private Integer stock;
	private List<String> imageUrl;
	private String categoryName;
	private String categoryDescription;
	// 💡 FIX: Changed to use the new ProductVariantResponseDTO
	private List<ProductVariantResponseDTO> variants;
	private List<ProductReviewResponseDTO> reviews;
}