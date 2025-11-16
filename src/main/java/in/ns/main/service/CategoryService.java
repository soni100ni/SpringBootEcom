package in.ns.main.service;

import java.util.List;
import java.util.Optional;

import in.ns.main.entity.Category;

public interface CategoryService {
	Optional<Category> findByName(String name);
	Category save(Category category);
	List<Category> findAll();
	Category update(Long id, Category category);
	void delete(Long id);

}
