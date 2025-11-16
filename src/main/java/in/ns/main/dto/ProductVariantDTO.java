package in.ns.main.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ProductVariantDTO {

	@NotBlank(message = "Size cannot be blank")
	private String size;

	@NotBlank(message = "Color cannot be blank")
	private String color;

	@NotNull(message = "Price cannot be null")
	@Min(value = 0, message = "Price cannot be negative")
	private BigDecimal price;

	@NotNull(message = "Stock cannot be null")
	@Min(value = 0, message = "Stock cannot be negative")
	private Integer stock;
}
