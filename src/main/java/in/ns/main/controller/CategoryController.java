package in.ns.main.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import in.ns.main.entity.Category;
import in.ns.main.service.CategoryService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

	private final CategoryService categoryService;

	@GetMapping
	public ResponseEntity<?> getAll() {
		List<Category> categories = categoryService.findAll();
		return ResponseEntity.ok(Map.of("data", categories));
	}

	@PostMapping
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<?> create(@RequestBody Category category) {
		return ResponseEntity.ok(Map.of("message", "Category created", "data",
				categoryService.save(category)));
	}

	@PutMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<?> update(@PathVariable Long id,
			@RequestBody Category category) {

		// 💡 FIX: Add try-catch block to handle the RuntimeException from the
		// service.
		try {
			Category updated = categoryService.update(id, category);
			return ResponseEntity
					.ok(Map.of("message", "Category updated", "data", updated));
		} catch (RuntimeException e) {
			// Return 404 NOT FOUND status if the category doesn't exist
			return ResponseEntity.status(404)
					.body(Map.of("message", e.getMessage()));
		}
	}
	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<?> delete(@PathVariable Long id) {
		categoryService.delete(id);
		return ResponseEntity.ok(Map.of("message", "Category deleted"));
	}
}
