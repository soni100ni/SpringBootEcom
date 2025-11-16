package in.ns.main.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ProductReviewDTO {

	@NotBlank(message = "Comment cannot be blank")
	private String reviewComment;

	@Min(value = 1, message = "Rating must be >= 1")
	@Max(value = 5, message = "Rating must be <= 5")
	private Integer reviewRating;
}
