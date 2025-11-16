package in.ns.main.service;

import java.util.List;

import in.ns.main.dto.ProductVariantDTO;
import in.ns.main.entity.Product;
import in.ns.main.entity.ProductVariant;

public interface ProductVariantService {

	ProductVariant createVariant(ProductVariantDTO dto, Product product);

	ProductVariant updateVariant(Long variantId, ProductVariantDTO dto);

	void deleteVariant(Long variantId);

	void deleteByProductId(Long productId);

	List<ProductVariant> getVariantsByProduct(Long productId);
}
