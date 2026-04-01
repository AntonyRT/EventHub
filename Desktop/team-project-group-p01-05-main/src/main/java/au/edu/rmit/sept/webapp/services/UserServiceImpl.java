package au.edu.rmit.sept.webapp.services;

import au.edu.rmit.sept.webapp.models.User;
import au.edu.rmit.sept.webapp.repositories.UserRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class UserServiceImpl implements UserService {
    private final UserRepository repo;

    public UserServiceImpl(UserRepository repo) {
        this.repo = repo;
    }

    @Override
    public int getUserIdByUsername(String username) {
        return repo.getUserIdByUsername(username);
    }

    @Override
    public User findByUsername(String username) {
        return repo.findByUsername(username);
    }
    
    @Override
    public User findById(int userId) {
        return repo.findById(userId);
    }

    @Override
    public List<User> listAllUsers() {
        return repo.listAllUsers();
    }

    @Override
    public List<User> listAllUsersSorted(String sortBy, String order) {
        // validate inputs before passing to repository
        if (sortBy == null || sortBy.isBlank()) {
            sortBy = "username";
        }
        if (order == null || order.isBlank()) {
            order = "ASC";
        }
        return repo.listAllUsersSorted(sortBy, order);
    }

    @Override
    public void updateUserEnabled(int userId, boolean enabled) {
        repo.updateUserEnabled(userId, enabled);
    }

}

