package au.edu.rmit.sept.webapp.services;

import java.util.List;
import org.springframework.stereotype.Service;
import au.edu.rmit.sept.webapp.models.Category;
import au.edu.rmit.sept.webapp.repositories.CategoryRepository;

@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository repo;

    public CategoryServiceImpl(CategoryRepository repo) {
        this.repo = repo;
    }

    @Override
    public List<Category> getAllCategories() {
        return repo.getAllCategories();
    }
}