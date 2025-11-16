package in.ns.main.dto;

import java.math.BigDecimal;
import java.util.List;

import lombok.Data;

@Data
public class ProductRequestDTO {
	private String name;
	private String description;
	private BigDecimal price;
	private Integer stock;
	private List<String> imageUrl;

	private String categoryName;
	private String categoryDescription;

	private List<ProductVariantDTO> variants; // optional
}
