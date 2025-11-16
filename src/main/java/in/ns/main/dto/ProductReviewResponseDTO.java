package in.ns.main.dto;

import lombok.Data;

@Data
public class ProductReviewResponseDTO {
	private Long id;
	private String reviewerName;
	private String reviewComment;
	private Integer reviewRating;
}
