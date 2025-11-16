package in.ns.main.entity;

import java.math.BigDecimal;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderItem {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne
	@JoinColumn(name = "order_id", nullable = false)
	@JsonIgnore // hide full Order object in response
	private Order order;

	@ManyToOne
	@JoinColumn(name = "product_id", nullable = false)
	private Product product;

	@ManyToOne
	@JoinColumn(name = "variant_id")
	private ProductVariant variant; // optional

	@Column(nullable = false)
	private Integer quantity;

	@Column(nullable = false)
	private BigDecimal price;

	// -----------------------------
	// Custom JSON for admin response
	// -----------------------------
	@JsonProperty("product")
	public Map<String, Object> getProductInfo() {
		if (product == null)
			return null;
		return Map.of("id", product.getId(), "name", product.getName(), "price",
				product.getPrice());
	}

	@JsonProperty("variant")
	public Map<String, Object> getVariantInfo() {
		if (variant == null)
			return null;
		return Map.of("id", variant.getId(), "size", variant.getSize(), "color",
				variant.getColor(), "price", variant.getPrice());
	}
}
