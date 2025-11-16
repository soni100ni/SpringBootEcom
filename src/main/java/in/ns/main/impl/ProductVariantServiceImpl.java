package in.ns.main.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import in.ns.main.dto.ProductVariantDTO;
import in.ns.main.entity.Product;
import in.ns.main.entity.ProductVariant;
import in.ns.main.repository.ProductVariantRepository;
import in.ns.main.service.ProductVariantService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductVariantServiceImpl implements ProductVariantService {

	private final ProductVariantRepository variantRepository;

	@Override
	public ProductVariant createVariant(ProductVariantDTO dto,
			Product product) {
		ProductVariant variant = ProductVariant.builder().size(dto.getSize())
				.color(dto.getColor()).price(dto.getPrice())
				.stock(dto.getStock()).product(product).build();
		return variantRepository.save(variant);
	}

	@Override
	public ProductVariant updateVariant(Long variantId, ProductVariantDTO dto) {
		ProductVariant existing = variantRepository.findById(variantId)
				.orElseThrow(() -> new RuntimeException(
						"Variant not found with id: " + variantId));

		existing.setSize(dto.getSize());
		existing.setColor(dto.getColor());
		existing.setPrice(dto.getPrice());
		existing.setStock(dto.getStock());

		return variantRepository.save(existing);
	}

	@Override
	public void deleteVariant(Long variantId) {
		ProductVariant existing = variantRepository.findById(variantId)
				.orElseThrow(() -> new RuntimeException(
						"Variant not found with id: " + variantId));
		variantRepository.delete(existing);
	}

	@Override
	@Transactional
	public void deleteByProductId(Long productId) {
		List<ProductVariant> variants = variantRepository
				.findByProduct_Id(productId);
		variantRepository.deleteAll(variants);
	}

	@Override
	public List<ProductVariant> getVariantsByProduct(Long productId) {
		return variantRepository.findByProduct_Id(productId);
	}
}
