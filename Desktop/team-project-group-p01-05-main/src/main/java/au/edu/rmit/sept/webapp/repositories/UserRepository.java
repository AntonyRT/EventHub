package au.edu.rmit.sept.webapp.repositories;

import au.edu.rmit.sept.webapp.models.User;
import java.util.List;

public interface UserRepository {
    User findByUsername(String username);
    User findById(int userId);
    int getUserIdByUsername(String username);
    public List<User> listAllUsers();
    public List<User> listAllUsersSorted(String sortBy, String order);
    void updateUserEnabled(int userId, boolean enabled);
}
