package au.edu.rmit.sept.webapp.services;
import au.edu.rmit.sept.webapp.models.User;
import java.util.List;

public interface UserService {
    int getUserIdByUsername(String username);
    User findByUsername(String username);
    User findById(int userId);
    List<User> listAllUsers();
    List<User> listAllUsersSorted(String sortBy, String order);
    void updateUserEnabled(int userId, boolean enabled);
}
