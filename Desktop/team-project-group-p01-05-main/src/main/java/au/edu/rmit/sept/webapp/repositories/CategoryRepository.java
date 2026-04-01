package au.edu.rmit.sept.webapp.repositories;

import java.util.List;
import au.edu.rmit.sept.webapp.models.Category;

public interface CategoryRepository {

    public List<Category> getAllCategories();
    
}
