package au.edu.rmit.sept.webapp.repositories;

import au.edu.rmit.sept.webapp.models.Category;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import javax.sql.DataSource;
import java.util.List;
import java.sql.Connection;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class CategoryRepositoryTest {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private Flyway flyway;

    private CategoryRepository repo;

    @BeforeEach
    void setUp() {
        flyway.migrate();
        repo = new CategoryRepositoryImpl(dataSource);
    }

    @AfterEach
    void tearDown() {
        flyway.clean();
    }

    @Test
    void shouldReturnAllCategories() {
        List<Category> categories = repo.getAllCategories();

        assertNotNull(categories);
        assertEquals(5, categories.size());
    }

    @Test
    void shouldReturnEmptyListWhenNoCategoriesExist() throws Exception {
    
        try (Connection conn = dataSource.getConnection();
            Statement stmt = conn.createStatement()) {
            stmt.execute("DELETE FROM EVENTS");
            stmt.execute("DELETE FROM CATEGORIES");
        }

        List<Category> categories = repo.getAllCategories();

        assertNotNull(categories);
        assertTrue(categories.isEmpty(), "Expected empty list when table has no categories");
    }
}