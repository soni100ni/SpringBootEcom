package in.ns.main.repository;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import in.ns.main.entity.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {
	Optional<Category> findByName(String name);
}