package in.ns.main.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import in.ns.main.entity.Category;
import in.ns.main.repository.CategoryRepository;
import in.ns.main.service.CategoryService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

	private final CategoryRepository categoryRepository;

	@Override
	public Optional<Category> findByName(String name) {
		return categoryRepository.findByName(name);
	}

	@Override
	public Category save(Category category) {
		return categoryRepository.save(category);
	}

	@Override
	public List<Category> findAll() {
		// 💡 FIX 1: Implement findAll()
		return categoryRepository.findAll();
	}

	@Override
	public Category update(Long id, Category category) {
		// 💡 FIX 2: Implement update() logic
		Category existingCategory = categoryRepository.findById(id)
				.orElseThrow(() -> new RuntimeException(
						"Category not found with ID: " + id)); // Find the
																// existing
																// entity

		// Update the fields of the existing entity
		existingCategory.setName(category.getName());
		existingCategory.setDescription(category.getDescription());

		return categoryRepository.save(existingCategory); // Save the updated
															// entity
	}

	@Override
	public void delete(Long id) {
		Category category = categoryRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Category not found"));
		categoryRepository.delete(category);
	}
}