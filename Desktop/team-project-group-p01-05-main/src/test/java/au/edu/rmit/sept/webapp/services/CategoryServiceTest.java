package au.edu.rmit.sept.webapp.services;

import au.edu.rmit.sept.webapp.models.Category;
import au.edu.rmit.sept.webapp.repositories.CategoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CategoryServiceTest {

    private CategoryRepository repo;
    private CategoryServiceImpl service;

    @BeforeEach
    void setUp() {
        repo = mock(CategoryRepository.class);
        service = new CategoryServiceImpl(repo);
    }

    @Test
    void shouldReturnCategoriesFromRepository() {
        List<Category> mockCategories = List.of(
                new Category(1, "Tech"),
                new Category(2, "Business")
        );

        when(repo.getAllCategories()).thenReturn(mockCategories);

        List<Category> result = service.getAllCategories();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Tech", result.get(0).name());
        assertEquals("Business", result.get(1).name());

        verify(repo, times(1)).getAllCategories();
    }

    @Test
    void shouldReturnEmptyListWhenRepositoryReturnsEmpty() {
        when(repo.getAllCategories()).thenReturn(List.of());

        List<Category> result = service.getAllCategories();

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(repo, times(1)).getAllCategories();
    }
}